(ns clojureproject.AyeKyiKyiCho_Exercise2
  (:require [clojure.string :as str]) ; For string manipulation
  (:import (javax.swing JFrame JPanel JLabel JTextField JButton JTable JScrollPane)
           (javax.swing.table DefaultTableModel)
           (java.awt GridBagLayout GridBagConstraints Insets Dimension Toolkit)
           (java.awt.event ActionListener)))

;; Soundex implementation (unchanged)
(defn soundex [word]
  "Generates the Soundex code for a given word based on its pronunciation."
  (let [soundex-map {\B 1, \F 1, \P 1, \V 1
                     \C 2, \G 2, \J 2, \K 2, \Q 2, \S 2, \X 2, \Z 2
                     \D 3, \T 3
                     \L 4
                     \M 5, \N 5
                     \R 6}
        input (str/upper-case word)
        first-letter (first input)
        rest-letters (rest input)]
    (loop [remaining rest-letters
           last-sound -1
           code (str first-letter)
           sound-count 0]
      (if (or (empty? remaining) (>= sound-count 3))
        (str code (apply str (repeat (- 4 (count code)) "0")))
        (let [char (first remaining)
              sound-code (soundex-map char)]
          (if (or (nil? sound-code)
                  (contains? #{\A \E \I \O \U \H \W \Y} char))
            (recur (rest remaining) last-sound code sound-count)
            (if (not= sound-code last-sound)
              (recur (rest remaining) sound-code
                     (str code sound-code)
                     (inc sound-count))
              (recur (rest remaining) last-sound code sound-count))))))))

;; GUI implementation with smaller controls inside the table
(defn create-gui []
  (let [frame (JFrame. "Exercise2_2025-Soundex Generator By Aye Kyi Kyi Cho (StdID-1276026)") ; Create a window
        table-panel (JPanel. (GridBagLayout.)) ; Use GridBagLayout for table and input
        c (GridBagConstraints.) ; Create a GridBagConstraints instance
        input-label (JLabel. "Enter a word:")
        input-field (JTextField. 17)             ; Smaller text field
        generate-button (JButton. "Generate")   ; Smaller button
        column-names (to-array ["No." "Word" "Sound Code"]) ; Column names for the table
        table-model (DefaultTableModel. column-names 0) ; Table model with initial column names
        table (JTable. table-model)             ; JTable with the table model
        scroll-pane (JScrollPane. table)       ; Add a scroll pane for the table

        ;; Description JLabel to show the soundex description
        description-text (JLabel. (str "Code Letters Description\n"
                                       "1 B, F, P, V Labial\n"
                                       "2 C, G, J, K, Q, S, X, Z Gutterals and sibilants\n"
                                       "3 D, T Dental\n"
                                       "4 L Long liquid\n"
                                       "5 M, N Nasal\n"
                                       "6 R Short liquid\n"
                                       "SKIP A, E, H, I, O, U, W, Y Vowels (and H, W, and Y) are skipped."))]

    ;; Set preferred sizes for even smaller controls
    (.setPreferredSize input-label (Dimension. 100 20))    ; Longer label
    (.setPreferredSize input-field (Dimension. 80 20))     ; Smaller text field
    (.setPreferredSize generate-button (Dimension. 90 20)) ; Smaller button
    (.setPreferredSize scroll-pane (Dimension. 300 200))   ; Scroll pane for table
    (.setPreferredSize description-text (Dimension. 400 100)) ; Increase size for the description label

    ;; Add components to the table panel using GridBagLayout
    (set! (. c -gridx) 0) (set! (. c -gridy) 0) (set! (. c -weightx) 0) (set! (. c -fill) GridBagConstraints/NONE) (set! (. c -insets) (Insets. 5 5 5 5))
    (.add table-panel input-label c)
    (set! (. c -gridx) 1) (set! (. c -weightx) 0) (set! (. c -fill) GridBagConstraints/NONE)
    (.add table-panel input-field c)
    (set! (. c -gridx) 2) (set! (. c -weightx) 0) (set! (. c -fill) GridBagConstraints/NONE)
    (.add table-panel generate-button c)
    (set! (. c -gridx) 0) (set! (. c -gridy) 1) (set! (. c -gridwidth) 3) (set! (. c -weightx) 1.0) (set! (. c -weighty) 1.0) (set! (. c -fill) GridBagConstraints/BOTH)
    (.add table-panel scroll-pane c)
    (set! (. c -gridx) 0) (set! (. c -gridy) 2) (set! (. c -gridwidth) 3) (set! (. c -weightx) 1.0) (set! (. c -weighty) 0.2) (set! (. c -fill) GridBagConstraints/NONE)
    (.add table-panel description-text c)  ;; Add the description at the bottom

    ;; Add action listener to the button
    (.addActionListener generate-button
                        (proxy [ActionListener] []
                          (actionPerformed [event]
                            (let [word (.getText input-field) ; Get the word from the input field
                                  soundex-code (soundex word) ; Generate the Soundex code
                                  row-count (.getRowCount table-model) ; Get current row count
                                  entry-number (inc row-count)] ; Increment row count for numbering
                              (.addRow table-model (to-array [entry-number word soundex-code])))))) ; Append the number, word, and Soundex code

    ;; Configure the frame
    (.add frame table-panel)
    (.setDefaultCloseOperation frame JFrame/EXIT_ON_CLOSE)

    ;; Set the frame size and center it on the screen
    (let [screen-size (.getScreenSize (Toolkit/getDefaultToolkit))
          frame-width 600
          frame-height 400]
      (.setSize frame frame-width frame-height)
      (.setLocation frame (/ (- (.width screen-size) frame-width) 2)
                    (/ (- (.height screen-size) frame-height) 2)))

    ;; Make the frame visible
    (.setVisible frame true)))

;; Main function to launch the GUI
(defn -main []
  (create-gui))
