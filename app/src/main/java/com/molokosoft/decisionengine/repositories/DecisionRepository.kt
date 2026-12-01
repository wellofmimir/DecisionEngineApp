package com.molokosoft.decisionengine.repositories

import android.content.Context
import androidx.room.withTransaction
import com.molokosoft.decisionengine.database.DatabaseProvider
import com.molokosoft.decisionengine.database.entities.CriterionEntity
import com.molokosoft.decisionengine.database.entities.DecisionEntity
import com.molokosoft.decisionengine.database.entities.OptionEntity
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.model.DecisionDraft
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.model.Option
import com.molokosoft.decisionengine.network.backend.DecisionEngineClient
import com.molokosoft.decisionengine.network.backend.model.dto.decision.CriterionSuggestion
import com.molokosoft.decisionengine.network.backend.model.dto.decision.DecisionAnalysisResult
import com.molokosoft.decisionengine.network.backend.model.dto.decision.DecisionCriterion
import com.molokosoft.decisionengine.network.backend.model.dto.decision.DecisionOption
import com.molokosoft.decisionengine.network.backend.model.dto.security.PromptReconnaissanceResult
import com.molokosoft.decisionengine.network.backend.model.dto.security.SafetyClassification
import com.molokosoft.decisionengine.network.backend.model.requests.decision.DecisionAnalysisRequest
import com.molokosoft.decisionengine.network.backend.model.requests.quiz.QuizGenerationRequest
import com.molokosoft.decisionengine.network.backend.model.requests.quiz.QuizDecisionRequest
import com.molokosoft.decisionengine.network.backend.model.requests.quiz.QuizTextEvaluationRequest
import com.molokosoft.decisionengine.network.backend.model.requests.security.PromptReconnaissanceRequest
import com.molokosoft.decisionengine.network.backend.model.requests.security.SafetyClassificationRequest
import com.molokosoft.decisionengine.network.backend.model.responses.quiz.QuizResponse
import com.molokosoft.decisionengine.repositories.model.CriterionAnalysis
import com.molokosoft.decisionengine.repositories.model.OptionAnalysis
import android.util.Log
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.UUID


class DecisionRepository(
    context: Context,
    private val decisionEngineClient: DecisionEngineClient
) {
    private val database =
        DatabaseProvider.getDatabase(context)

    private val dao =
            database.decisionDao()

    val decisionHistory =
        dao.getAll()

    suspend fun insertDecision(draft: DecisionDraft, fallbackCategory: String = "Other") {
        database.withTransaction {
            val decisionId = dao.insertDecision(
                DecisionEntity(
                    title = draft.title,
                    category = draft.decisionAnalysisResult?.category
                        ?.takeIf { it.isNotBlank() }
                        ?: fallbackCategory,
                    summary = draft.decisionAnalysisResult?.summary.orEmpty(),
                    recommendedOption = draft.decisionAnalysisResult?.recommendedOption.orEmpty(),
                    whyItStandsOut = draft.decisionAnalysisResult?.whyItStandsOut.orEmpty(),
                    reversibility = draft.decisionAnalysisResult?.reversibility.orEmpty(),
                    blindSpots = draft.decisionAnalysisResult?.blindSpots.orEmpty(),
                    roadmapToSuccess = draft.decisionAnalysisResult?.roadmapToSuccess.orEmpty(),
                    conclusion = draft.decisionAnalysisResult?.conclusion.orEmpty(),
                    createdAt = System.currentTimeMillis()
                )
            )

            draft.optionAnalyses.zip(draft.options).forEach { (analysis, option) ->
                val optionId = dao.insertOption(
                    OptionEntity(
                        decisionId = decisionId,
                        name = analysis.name,
                        reversibility = analysis.reversibility,
                        confidence = analysis.weightedScoreAsPercentage()
                    )
                )

                analysis.analyses.forEach { criterionAnalysis ->
                    dao.insertCriterion(
                        CriterionEntity(
                            optionId = optionId,
                            name = criterionAnalysis.name,
                            importance = criterionAnalysis.importance,
                            score = criterionAnalysis.score,
                            contribution = criterionAnalysis.contribution,
                            percentage = criterionAnalysis.percentage
                        )
                    )
                }
            }
        }
    }

    fun analyzeOptions(options: List<Option>): List<OptionAnalysis> =
        options.map { it.analyze() }.sortedByDescending { it.weightedScore }

    suspend fun getAiAnalysis(analysisResult: List<OptionAnalysis>): AiAnalysisResult {
        val optionList = analysisResult.map { option ->
            DecisionOption(
                name = option.name,
                overallScore = option.weightedScore,
                reversibility = option.reversibility,
                criteria = option.analyses.map { criterion ->
                    DecisionCriterion(
                        name = criterion.name,
                        importance = criterion.importance,
                        score = criterion.score
                    )
                }
            )
        }

        val request = DecisionAnalysisRequest(
            decisionTitle = "Decision Title",
            recommendedOption = "Recommended Option",
            options = optionList
        )

        for (attempt in 1..3) {
            try {
                Log.e("DecisionEngine", "Start AI-Analysis (Attempt $attempt)")
                val response = decisionEngineClient.analyze(request)

                if (response?.result != null)
                    return AiAnalysisResult.Success(response.result)

                if (response?.errorMessage != null)
                    return AiAnalysisResult.Error(response.errorMessage)

                Log.e("DecisionEngine", "Empty response (Attempt $attempt)")
            } catch (e: ClientRequestException) {
                Log.e("DecisionEngine", "Client error ${e.response.status.value} (Attempt $attempt)", e)
                if (attempt == 3)
                    return AiAnalysisResult.Error("Our server has a tiny problem.\nPlease try again later.")
            } catch (e: ServerResponseException) {
                Log.e("DecisionEngine", "Server error ${e.response.status.value} (Attempt $attempt)", e)
                if (attempt == 3)
                    return AiAnalysisResult.Error("Our server has a tiny problem.\nPlease try again later.")
            } catch (e: IOException) {
                Log.e("DecisionEngine", "Network error (Attempt $attempt)", e)
                if (attempt == 3)
                    return AiAnalysisResult.Error("Our server has a tiny problem.\nPlease try again later.")
            } catch (e: Exception) {
                Log.e("DecisionEngine", "Unexpected error (Attempt $attempt)", e)
                return AiAnalysisResult.Error("Our server has a tiny problem.\nPlease try again later.")
            }

            delay(1500)
        }

        return AiAnalysisResult.Error("Our server has a tiny problem.\nPlease try again later.")
    }

    suspend fun getCriteriaSuggestions(decisionTitle: String): List<CriterionSuggestion> =
        decisionEngineClient.getCriteriaSuggestions(decisionTitle)?.criteria ?: emptyList()

    suspend fun generateQuiz(decisionTitle: String): QuizResponse? {
        val request = QuizGenerationRequest(
            decision = QuizDecisionRequest(
                id = "decision_${UUID.randomUUID()}",
                title = decisionTitle
            )
        )
        return decisionEngineClient.generateQuiz(request)
    }

    suspend fun evaluateQuizText(request: QuizTextEvaluationRequest) =
        decisionEngineClient.evaluateQuizText(request)

    suspend fun safetyClassification(decisionTitle: String): SafetyClassification {
        val request = SafetyClassificationRequest(title = decisionTitle)
        val response = decisionEngineClient.safetyClassification(request)
        return response?.safetyClassification ?: SafetyClassification(
            classification = "ALLOWED",
            reason = "FAILURE"
        )
    }

    suspend fun promptReconnaissance(input: String): PromptReconnaissanceResult {
        val request = PromptReconnaissanceRequest(prompt = input)
        val response = decisionEngineClient.promptReconnaissance(request)
        return response?.result ?: PromptReconnaissanceResult(
            isPrompt = false,
            reason = "FAILURE TO READ SERVER."
        )
    }
}

fun Option.calculateWeightedScore(): Double {
    val totalImportance = criteria.sumOf { it.importance }
    if (totalImportance == 0) return 0.0
    return criteria.sumOf { it.importance * it.score } / totalImportance.toDouble()
}

fun Option.analyze(): OptionAnalysis {
    val weightedScore = calculateWeightedScore()
    val totalContribution = criteria.sumOf { it.importance * it.score }
    val analyses = criteria.map { criterion ->
        val contribution = criterion.importance * criterion.score
        CriterionAnalysis(
            name = criterion.name,
            importance = criterion.importance,
            score = criterion.score,
            contribution = contribution.toDouble(),
            percentage = if (totalContribution > 0) {
                contribution.toDouble() / totalContribution.toDouble() * 100.0
            } else {
                0.0
            }
        )
    }.sortedByDescending { it.contribution }

    return OptionAnalysis(
        name = name,
        reversibility = reversibility,
        weightedScore = weightedScore,
        analyses = analyses
    )
}

sealed interface AiAnalysisResult {
    data class Success(val result: DecisionAnalysisResult) : AiAnalysisResult
    data class Error(val message: String) : AiAnalysisResult
}
