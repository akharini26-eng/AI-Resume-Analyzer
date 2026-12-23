from improvement import generate_improvements
from flask import Flask, request, jsonify

app = Flask(__name__)

SKILLS = [
    "Java",
    "Python",
    "C",
    "C++",
    "JavaScript",
    "HTML",
    "CSS",
    "SQL",
    "MySQL",
    "Spring Boot",
    "Spring MVC",
    "React",
    "Node.js",
    "Flask",
    "Django",
    "REST API",
    "Machine Learning",
    "Data Science",
    "Git",
    "GitHub"
]

@app.route("/", methods=["GET"])
def home():
    return "AI Resume Analyzer Python Service is Running!"


@app.route("/analyze", methods=["POST"])
def analyze_resume():

    data = request.get_json()
    resume_text = data.get("resumeText", "")
    improvement_suggestions = generate_improvements(resume_text)

    text = resume_text.lower()

    found_skills = []

    for skill in SKILLS:
        if skill.lower() in text:
            found_skills.append(skill)

        # Job description matching
    job_description = data.get("jobDescription", "")
    job_text = job_description.lower()

    required_skills = []

    for skill in SKILLS:
        if skill.lower() in job_text:
            required_skills.append(skill)

    matched_skills = [
        skill for skill in required_skills
        if skill in found_skills
    ]

    missing_skills = [
        skill for skill in required_skills
        if skill not in found_skills
    ]


    # Personalized skill recommendations

    recommendation_map = {
        "Java": "Practice Java OOP, collections and exception handling.",
        "Python": "Learn Python fundamentals, functions and OOP.",
        "Spring Boot": "Build REST APIs using Spring Boot.",
        "Spring MVC": "Learn MVC architecture and Spring controllers.",
        "MySQL": "Practice SQL queries, joins and database design.",
        "SQL": "Learn SQL queries, joins and subqueries.",
        "React": "Learn React components, hooks and state management.",
        "JavaScript": "Practice JavaScript ES6 and DOM manipulation.",
        "HTML": "Learn semantic HTML and webpage structure.",
        "CSS": "Practice CSS layouts, Flexbox and Grid.",
        "Git": "Learn Git commands and version control.",
        "GitHub": "Practice GitHub repositories and collaboration.",
        "REST API": "Learn REST API design and HTTP methods.",
        "Node.js": "Learn Node.js and Express.js.",
        "Docker": "Learn Docker containers and images.",
        "AWS": "Learn AWS cloud fundamentals and deployment.",
        "Machine Learning": "Study ML algorithms and model evaluation.",
        "Data Science": "Practice data analysis using Pandas."
    }

    recommendations = []

    for skill in missing_skills:
        if skill in recommendation_map:
            recommendations.append({
                "skill": skill,
                "recommendation": recommendation_map[skill]
            })


    if required_skills:
        match_percentage = round(
            len(matched_skills) / len(required_skills) * 100
        )
    else:
        match_percentage = 0
    
    # Resume completeness score
    score = 0
    feedback = []

    # Skills - 30 points
    skill_score = min(len(found_skills) * 3, 30)
    score += skill_score

    if skill_score < 30:
        feedback.append("Add more relevant technical skills.")

    # Education - 15 points
    if any(word in text for word in
           ["education", "bachelor", "degree", "university"]):
        score += 15
    else:
        feedback.append("Add an Education section.")

    # Experience - 15 points
    if any(word in text for word in
           ["experience", "internship", "worked"]):
        score += 15
    else:
        feedback.append("Add your work experience or internships.")

    # Projects - 15 points
    if "project" in text:
        score += 15
    else:
        feedback.append("Include your project details.")

    # Contact details - 10 points
    if "@" in text and any(char.isdigit() for char in text):
        score += 10
    else:
        feedback.append("Check your email and phone number.")

    # Summary - 5 points
    if any(word in text for word in
           ["summary", "objective", "profile"]):
        score += 5
    else:
        feedback.append("Add a professional summary or objective.")

    # Certifications - 5 points
    if "certification" in text or "certificate" in text:
        score += 5
    else:
        feedback.append("Add relevant certifications if available.")

    # Resume length - 5 points
    if len(text.split()) >= 200:
        score += 5
    else:
        feedback.append("Add more relevant details to your resume.")

    return jsonify({
        "skills": found_skills,
        "totalSkills": len(found_skills),
        "resumeScore": score,
        "feedback": feedback,
        "matchedSkills": matched_skills,
        "missingSkills": missing_skills,
        "jobMatchPercentage": match_percentage,
        "recommendations": recommendations,
        "improvementSuggestions": improvement_suggestions
    })


if __name__ == "__main__":
    app.run(port=5000, debug=True)
