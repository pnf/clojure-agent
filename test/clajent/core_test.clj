(ns clajent.core-test
  (:require [clojure.test :refer :all]
            [clojure.core.async :as async :refer [<! close!]]
            [clajent.core :as agent]))

(defn mystery [x]
  (Math/sin x))

(def mystery-tool
  (agent/function-tool "call-function" mystery "calls a function"
                       "x" :number "mystery parameter"))

(deftest function-tool-structure
  (testing "produces an FT record with the declared name"
    (is (= "call-function" (:name mystery-tool))))

  (testing "records the single parameter with correct metadata"
    (let [[param] (:params mystery-tool)]
      (is (= "x"                  (:name param)))
      (is (= :number              (:tpe param)))
      (is (= "mystery parameter"  (:description param)))))

  (testing "includes a tool-object for the API"
    (is (some? (:tool-object mystery-tool))))

  (testing "stores the original function as impl"
    (is (= mystery (:impl mystery-tool)))))

(deftest function-tool-dispatch
  (testing "impl returns correct values"
    (let [f (:impl mystery-tool)]
      (is (= (Math/sin 0.0)        (f 0.0)))
      (is (= (Math/sin 1.0)        (f 1.0)))
      (is (= (Math/sin (/ Math/PI 2)) (f (/ Math/PI 2)))))))

(def mystery-function-tool (agent/function-tool "mystery-function" mystery "calls a function"
                                             "x" :number "mystery parameter"))

(def tools [mystery-function-tool])

;; Not actually a test, but leave it here.  Later, we'll store/replay model conversation to make it a real test.
(defn demo1 [] (agent/process "Figure out what the mystery tool does." tools false))

;; Like demo1, but passes in an async channel for output and prints everything
;; it gets back on the channel
(defn demo2 []
  (let [out (async/chan)]
    (async/go-loop []
      (when-let [msg (<! out)]
        (println msg)
        (recur)))
    (agent/process "Figure out what the mystery tool does." tools false :channels [nil out])
    (close! out)))
