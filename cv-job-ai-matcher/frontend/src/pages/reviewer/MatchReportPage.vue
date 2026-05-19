<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from "vue";
import { RouterLink, useRoute } from "vue-router";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import LoadingState from "../../components/common/LoadingState.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import StatusBadge from "../../components/status/StatusBadge.vue";
import MatchScoreCard from "../../components/match/MatchScoreCard.vue";
import SkillChipList from "../../components/match/SkillChipList.vue";
import AiExplanationCard from "../../components/match/AiExplanationCard.vue";
import ProcessingTimeline from "../../components/match/ProcessingTimeline.vue";
import ReviewerDecisionPanel from "../../components/match/ReviewerDecisionPanel.vue";
import ReportMetaCard from "../../components/match/ReportMetaCard.vue";
import InsightListCard from "../../components/match/InsightListCard.vue";
import { getReviewerReport, submitReviewerFeedback } from "../../api/reviewerApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";
import { formatDate, normalizeList } from "../../utils/format";
import type { MatchReportResponse, ReviewerDecision } from "../../types/api";

const route = useRoute();
const authStore = useAuthStore();

const report = ref<MatchReportResponse | null>(null);
const loading = ref(true);
const error = ref("");
const feedbackLoading = ref(false);
const success = ref("");
const pollId = ref<number | null>(null);

const reportId = computed(() => Number(route.params.reportId));

const isProcessing = computed(
  () => report.value?.status === "PENDING" || report.value?.status === "PROCESSING",
);

const isFailed = computed(() => report.value?.status === "FAILED");

const canReview = computed(() =>
  Boolean(
    report.value &&
      ["COMPLETED", "REVIEWED", "APPROVED", "REJECTED"].includes(report.value.status),
  ),
);

const matchedSkills = computed(() => normalizeList(report.value?.matchedSkills));
const missingSkills = computed(() => normalizeList(report.value?.missingSkills));
const strengths = computed(() => normalizeList(report.value?.strengths));
const weaknesses = computed(() => normalizeList(report.value?.weaknesses));

function stopPolling() {
  if (pollId.value) {
    window.clearInterval(pollId.value);
    pollId.value = null;
  }
}

function shouldPoll() {
  return report.value?.status === "PENDING" || report.value?.status === "PROCESSING";
}

function ensurePolling() {
  stopPolling();

  if (shouldPoll()) {
    pollId.value = window.setInterval(() => {
      void loadReport(false);
    }, 2500);
  }
}

async function loadReport(showLoading = true) {
  if (!authStore.userId || Number.isNaN(reportId.value)) return;

  try {
    if (showLoading) loading.value = true;
    error.value = "";

    report.value = await getReviewerReport(authStore.userId, reportId.value);
    ensurePolling();
  } catch (err) {
    error.value = getApiErrorMessage(err);
    stopPolling();
  } finally {
    loading.value = false;
  }
}

async function submitFeedback(payload: {
  reviewerScore: number;
  reviewerNotes: string;
  decision: ReviewerDecision;
}) {
  if (!authStore.userId || !report.value) return;

  try {
    feedbackLoading.value = true;
    success.value = "";
    error.value = "";

    await submitReviewerFeedback(report.value.id, {
      reviewerId: authStore.userId,
      reviewerScore: payload.reviewerScore,
      reviewerNotes: payload.reviewerNotes,
      decision: payload.decision,
    });

    success.value = "Reviewer decision submitted successfully.";
    await loadReport(false);
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    feedbackLoading.value = false;
  }
}

onMounted(() => loadReport(true));
onUnmounted(stopPolling);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Human Review"
      :title="report ? `Match Report #${report.id}` : 'Match Report'"
      description="AI-assisted analysis with final human reviewer validation."
    >
      <template #actions>
        <RouterLink
          to="/reviewer"
          class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-bold text-primary"
        >
          Back to Dashboard
        </RouterLink>
      </template>
    </PageHeader>

    <LoadingState v-if="loading" title="Loading match report" />

    <ErrorState v-else-if="error && !report" :message="error" />

    <template v-else-if="report">
      <section class="mb-6 rounded-2xl border border-outline-variant bg-white p-6 shadow-sm">
        <div class="flex flex-col gap-5 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <div class="mb-3 flex flex-wrap items-center gap-3">
              <StatusBadge :status="report.status" />
              <span class="rounded-full border border-primary/20 bg-primary/5 px-3 py-1 font-mono text-xs font-semibold uppercase tracking-wider text-primary">
                AI assists. Humans decide.
              </span>
            </div>

            <h2 class="text-2xl font-bold text-on-surface">
              Candidate User #{{ report.userId }} · Job #{{ report.jobDescriptionId }}
            </h2>

            <p class="mt-2 text-sm text-on-surface-variant">
              Created {{ formatDate(report.createdAt) }} · CV Document #{{ report.cvDocumentId }}
            </p>
          </div>

          <button
            class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-bold text-primary transition hover:border-primary"
            @click="loadReport(true)"
          >
            Refresh Report
          </button>
        </div>
      </section>

      <p
        v-if="success"
        class="mb-6 rounded-lg border border-primary/20 bg-primary/5 px-4 py-3 text-sm font-semibold text-primary"
      >
        {{ success }}
      </p>

      <ErrorState v-if="error" class="mb-6" :message="error" />

      <ProcessingTimeline v-if="isProcessing" :status="report.status" />

      <ErrorState
        v-else-if="isFailed"
        title="AI analysis failed"
        message="The backend marked this match report as FAILED. The reviewer cannot submit a final decision until a completed analysis is available."
      />

      <template v-else>
        <div class="mb-6 grid gap-4 md:grid-cols-4">
          <ReportMetaCard label="Candidate" :value="`User #${report.userId}`" />
          <ReportMetaCard label="CV Document" :value="`CV #${report.cvDocumentId}`" />
          <ReportMetaCard label="Job" :value="`Job #${report.jobDescriptionId}`" />
          <ReportMetaCard label="Created" :value="formatDate(report.createdAt)" />
        </div>

        <div class="grid gap-6 lg:grid-cols-[360px_1fr]">
          <MatchScoreCard
            :score="report.overallScore"
            :recommendation="report.recommendation"
          />

          <AiExplanationCard
            :explanation="report.aiExplanation"
            :experience-match="report.experienceMatch"
            :education-match="report.educationMatch"
          />
        </div>

        <div class="mt-6 grid gap-6 lg:grid-cols-2">
          <section class="rounded-2xl border border-outline-variant bg-white p-6 shadow-sm">
            <SkillChipList title="Matched Skills" :items="matchedSkills" tone="matched" />

            <div class="mt-6">
              <SkillChipList title="Missing Skills" :items="missingSkills" tone="missing" />
            </div>
          </section>

          <div class="grid gap-6">
            <InsightListCard title="Strengths" :items="strengths" tone="positive" />
            <InsightListCard title="Weaknesses" :items="weaknesses" tone="negative" />
          </div>
        </div>

        <div class="mt-6">
          <ReviewerDecisionPanel
            :disabled="!canReview"
            :loading="feedbackLoading"
            @submit="submitFeedback"
          />
        </div>
      </template>
    </template>
  </AppLayout>
</template>