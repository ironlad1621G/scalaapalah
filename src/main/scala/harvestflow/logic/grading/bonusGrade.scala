package harvestflow.logic.grading

/** First-class function: pengali harga menurut grade (A +10%, B tetap, C -10%). */
val bonusGrade: String => Double =
  grade =>
    grade match
      case "A" => 1.10
      case "B" => 1.00
      case _   => 0.90
