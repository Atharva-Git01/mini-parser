import pandas as pd

# Read the generated analysis
df = pd.read_excel("NLP_Analysis.xlsx")

# Display basic info
print(f"Total resumes analyzed: {len(df)}")
print("\nTop 5 Resumes by Score:")
top_5 = df.sort_values(by="score", ascending=False).head(5)
print(top_5[["filename", "score", "experience", "qualification"]])

print("\nAverage Score:", df["score"].mean())
print("\nDistribution of Qualifications:")
print(df["qualification"].value_counts())
