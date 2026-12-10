package harvestflow.logic.grading

/** First-class function + conditional expression: berat -> grade A/B/C. */
val tentukanGrade: Int => String =
  berat =>
    if berat >= 800 then "A"
    else if berat >= 400 then "B"
    else "C"
