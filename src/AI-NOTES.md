AI-NOTES.md – Soundprint

AI Tools Used

I used ChatGPT and the AI-Tool in VS. Code to help plan the project, write and explain Java code, develop the analysis features, and debug errors.

What AI Got Wrong

1. Empty listening history

AI initially generated a mood percentage calculation that did not check whether the total number of plays was zero.

I tested the program with an empty history.csv and noticed that the percentages showed NaN. I fixed this by adding a condition that sets the percentages to 0.0 when there are no listening events.

2. Comparing periods with no data

AI initially generated comparison logic that still calculated mood and genre changes when one of the date ranges had no listening events.

I noticed this by testing an empty date range against a period with actual listening data. The results were misleading, so I added checks to skip the comparisons whenever either period is empty.

What I Learned

AI helped me structure the project into separate classes and implement features such as genre distribution, mood analysis, and listening comparisons.

However, I learned that generated code is not always correct just because it runs. Testing different inputs, understanding the calculations, and checking whether the results make sense were essential parts of developing Soundprint.

I also learned to give AI smaller tasks and review its code instead of relying on it to build everything at once.