package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.data

import com.molokosoft.decisionengine.R
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistTaskDefinition

val universityAdmissionChecklistMission = ChecklistMissionDefinition(
    id = "secure_university_admission",
    missionNumber = 1,
    title = "Secure your university admission",
    description = "Turn your university choice into a confirmed place.",
    whyItMatters = "Admission is only the first step. Completing each requirement on time helps protect your place and gives you a clear start to university life.",
    iconResource = R.drawable.education_foreground,
    tasks = listOf(
        ChecklistTaskDefinition(
            id = "verify_admission_requirements",
            title = "Verify admission requirements",
            description = "Review the official requirements for your program, including grades, language tests, prerequisites, and any additional selection criteria."
        ),
        ChecklistTaskDefinition(
            id = "prepare_documents",
            title = "Prepare your documents",
            description = "Gather your transcripts, identification, certificates, references, and any other documents requested by the university."
        ),
        ChecklistTaskDefinition(
            id = "confirm_deadlines",
            title = "Confirm important deadlines",
            description = "Add application, scholarship, housing, and enrollment deadlines to your calendar, with reminders a few days in advance."
        ),
        ChecklistTaskDefinition(
            id = "complete_enrollment",
            title = "Complete your enrollment",
            description = "Accept your place and submit the enrollment forms, payments, and identity checks required to become an official student."
        ),
        ChecklistTaskDefinition(
            id = "verify_confirmation",
            title = "Verify your confirmation",
            description = "Check that the university has received everything and save your official enrollment confirmation for your records."
        )
    )
)
