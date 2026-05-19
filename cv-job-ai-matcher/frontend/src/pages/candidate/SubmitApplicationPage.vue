<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from "vue";
import { RouterLink, useRoute } from "vue-router";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import LoadingState from "../../components/common/LoadingState.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import EmptyState from "../../components/common/EmptyState.vue";
import StatusBadge from "../../components/status/StatusBadge.vue";
import ScoreBadge from "../../components/status/ScoreBadge.vue";
import { getUserCvs } from "../../api/cvApi";
import { getJobs } from "../../api/jobApi";
import { createMatch, getMatch } from "../../api/matchApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";
import { formatDate } from "../../utils/format";
import type { CvDocumentResponse, JobDescriptionResponse, MatchReportResponse } from "../../types/api";

const route = useRoute();
const authStore = useAuthStore();

const cvs = ref<CvDocumentResponse[]>([]);
const jobs = ref<JobDescriptionResponse[]>([]);
const selectedCvId = ref<number | null>(null);
const selectedJobId = ref<number | null>(route.query.jobId ? Number(route.query.jobId) : null);

const loading = ref(true);
const submitting = ref(false);
const error = ref("");
const createdMatch = ref<MatchReportResponse | null>(null);
const pollId = ref<number | null>(null);

const canSubmit = computed(() => Boolean(selectedCvId.value && selectedJobId.value && !submitting.value));

const selectedJob = computed(() => jobs.value.find((job) => job.id === selectedJobId.value));
const selectedCv = computed(() => cvs.value.find((cv) => cv.id === selectedCvId.value));

function stopPolling() {
  if (pollId.value) {
    window.clearInterval(pollId.value);
    pollId.value = null;
  }
}

function shouldPoll(status: string) {
  return status === "PENDING" || status === "PROCESSING";
}

async function pollMatch(matchId: number) {
  try {
    const latest = await getMatch(matchId);
    createdMatch.value = latest;

    if (!shouldPoll(latest.status)) {
      stopPolling();
    }
  } catch {
    stopPolling();
  }
}

function startPolling(matchId: number) {
  stopPolling();

  pollId.value = window.setInterval(() => {
    void pollMatch(matchId);
  }, 2500);
}

async function loadData() {
  if (!authStore.userId) return;

  try {
    loading.value = true;
    error.value = "";

    const [cvData, jobData] = await Promise.all([getUserCvs(authStore.userId), getJobs()]);

    cvs.value = cvData;
    jobs.value = jobData;

    if (!selectedCvId.value && cvData.length > 0) {
      selectedCvId.value = cvData[0].id;
    }
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

async function submitApplication() {
  if (!authStore.userId || !selectedCvId.value || !selectedJobId.value) return;

  try {
    submitting.value = true;
    error.value = "";

    const report = await createMatch({
      userId: authStore.userId,
      cvDocumentId: selectedCvId.value,
      jobDescriptionId: selectedJobId.value,
    });

    createdMatch.value = report;

    if (shouldPoll(report.status)) {
      startPolling(report.id);
    }
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    submitting.value = false;
  }
}

onMounted(loadData);
onUnmounted(stopPolling);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Application Submission"
      title="Apply to Job"
      description="Select one uploaded CV and one job description. This creates a match report and starts async AI processing."
    />

    <LoadingState v-if="loading" title="Loading CVs and jobs" />
    <ErrorState v-else-if="error" :message="error" />

    <div v-else class="grid gap-6 lg:grid-cols-[1.2fr_0.8fr]">
      <section class="rounded-xl border border-outline-variant bg-white p-6 shadow-sm">
        <EmptyState
          v-if="cvs.length === 0"
          title="No CVs available"
          message="Upload a PDF CV before submitting an application."
        >
          <template #actions>
            <RouterLink to="/candidate/cvs" class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white">
              Upload CV
            </RouterLink>
          </template>
        </EmptyState>

        <EmptyState
          v-else-if="jobs.length === 0"
          title="No jobs available"
          message="There are no job descriptions in the backend yet."
        />

        <template v-else>
          <div class="space-y-6">
            <div>
              <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
                Select CV
              </label>
              <select v-model.number="selectedCvId" class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3">
                <option v-for="cv in cvs" :key="cv.id" :value="cv.id">
                  CV #{{ cv.id }} — {{ cv.fileName }}
                </option>
              </select>
            </div>

            <div>
              <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
                Select Job
              </label>
              <select v-model.number="selectedJobId" class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3">
                <option :value="null" disabled>Select a job...</option>
                <option v-for="job in jobs" :key="job.id" :value="job.id">
                  Job #{{ job.id }} — {{ job.title }} · {{ job.company }}
                </option>
              </select>
            </div>

            <button
              class="w-full rounded-lg bg-primary px-5 py-3 font-bold text-white transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
              :disabled="!canSubmit"
              @click="submitApplication"
            >
              {{ submitting ? "Submitting..." : "Submit Application" }}
            </button>
          </div>
        </template>
      </section>

      <aside class="space-y-6">
        <section class="rounded-xl border border-outline-variant bg-white p-6 shadow-sm">
          <h2 class="text-lg font-bold text-on-surface">Selection Summary</h2>

          <div class="mt-5 space-y-4">
            <div class="rounded-lg bg-surface-low p-4">
              <p class="font-mono text-xs uppercase text-secondary">CV</p>
              <p class="mt-1 font-semibold">{{ selectedCv?.fileName ?? "No CV selected" }}</p>
            </div>

            <div class="rounded-lg bg-surface-low p-4">
              <p class="font-mono text-xs uppercase text-secondary">Job</p>
              <p class="mt-1 font-semibold">{{ selectedJob?.title ?? "No job selected" }}</p>
              <p v-if="selectedJob" class="mt-1 text-sm text-primary">{{ selectedJob.company }}</p>
            </div>
          </div>
        </section>

        <section v-if="createdMatch" class="rounded-xl border border-primary/20 bg-white p-6 shadow-sm">
          <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary">
            Match report created
          </p>

          <h2 class="mt-3 text-xl font-bold text-on-surface">Report #{{ createdMatch.id }}</h2>

          <div class="mt-5 flex flex-wrap gap-3">
            <StatusBadge :status="createdMatch.status" />
            <ScoreBadge :score="createdMatch.overallScore" />
          </div>

          <p class="mt-4 text-sm text-on-surface-variant">
            Created {{ formatDate(createdMatch.createdAt) }}. AI analysis may continue in the background.
          </p>

          <p v-if="shouldPoll(createdMatch.status)" class="mt-4 rounded-lg bg-surface-low p-4 text-sm text-primary">
            Processing is active. This page is polling the backend for updates.
          </p>

          <RouterLink
            to="/candidate/applications"
            class="mt-5 inline-flex rounded-lg border border-outline-variant px-4 py-2 text-sm font-bold text-primary"
          >
            View Applications
          </RouterLink>
        </section>
      </aside>
    </div>
  </AppLayout>
</template>