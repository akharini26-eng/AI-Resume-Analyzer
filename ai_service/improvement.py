
def generate_improvements(resume_text):

    text = resume_text.lower()
    suggestions = []

    # Professional Summary
    if "summary" not in text and "objective" not in text:
        suggestions.append({
            "title": "Add Professional Summary",
            "description": "Add a short professional summary explaining your technical background, strengths and career goals."
        })

    # Projects
    if "projects" not in text:
        suggestions.append({
            "title": "Add Projects",
            "description": "Include at least 2 or 3 technical projects. Explain the technologies used and what you developed."
        })

    # Experience
    if "experience" not in text and "internship" not in text:
        suggestions.append({
            "title": "Highlight Practical Experience",
            "description": "If you have completed internships, freelance work or practical training, include them in your resume."
        })

    # Certifications
    if "certification" not in text and "certifications" not in text:
        suggestions.append({
            "title": "Include Certifications",
            "description": "Add relevant programming, software development or technical certifications you have completed."
        })

    # Action verbs
    action_verbs = [
        "developed", "created", "implemented",
        "designed", "built", "managed", "improved"
    ]

    if not any(verb in text for verb in action_verbs):
        suggestions.append({
            "title": "Use Strong Action Verbs",
            "description": "Start project and experience descriptions with action verbs such as Developed, Created, Designed and Implemented."
        })

    # Numbers and measurable results
    if not any(char.isdigit() for char in resume_text):
        suggestions.append({
            "title": "Add Measurable Results",
            "description": "Where accurate, include numbers that demonstrate your project outcomes, such as performance improvements or users served."
        })


        # General improvement tips
    suggestions.append({
        "title": "Tailor Your Resume",
        "description": "Customize your resume for each job application by highlighting the skills and projects most relevant to the job description."
    })

    suggestions.append({
        "title": "Improve Project Descriptions",
        "description": "For each project, explain the problem, technologies used, your contribution and the final result."
    })

    suggestions.append({
        "title": "Check Resume Formatting",
        "description": "Use consistent headings, readable fonts, clear bullet points and professional formatting."
    })

    return suggestions
