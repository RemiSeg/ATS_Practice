<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import MetricCard from "../../components/common/MetricCard.vue";
import LoadingState from "../../components/common/LoadingState.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import EmptyState from "../../components/common/EmptyState.vue";
import StatusBadge from "../../components/status/StatusBadge.vue";
import ScoreBadge from "../../components/status/ScoreBadge.vue";
import { getApiErrorMessage } from "../../api/http";
import { getUserCvs } from "../../api/cvApi";
import { getUserMatches } from "../../api/matchApi";
import { useAuthStore } from "../../stores/authStore";
import { formatDate } from "../../utils/format";
import type { CvDocumentResponse, MatchReportResponse } from "../../types/api";

const authStore = useAuthStore();

const cvs = ref<CvDocumentResponse[]>([]);
const matches = ref<MatchReportResponse[]>([]);
const loading = ref(true);
const error = ref("");

const processingCount = computed(
  () => matches.value.filter((m) => m.status === "PENDING" || m.status === "PROCESSING").length,
);

const completedCount = computed(
  () =>
    matches.value.filter((m) =>
      ["COMPLETED", "REVIEWED", "APPROVED", "REJECTED"].includes(m.status),
    ).length,
);

const recentMatches = computed(() => matches.value.slice(0, 5));

async function loadDashboard() {
  if (!authStore.userId) return;

  try {
    loading.value = true;
    error.value = "";

    const [cvData, matchData] = await Promise.all([
      getUserCvs(authStore.userId),
      getUserMatches(authStore.userId),
    ]);

    cvs.value = cvData;
    matches.value = matchData;
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

onMounted(loadDashboard);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Candidate Workspace"
      title="Candidate Dashboard"
      description="Track your uploaded CVs, submitted applications, AI processing status, and reviewer outcomes."
    >
      <template #actions>
        <RouterLink
          to="/candidate/cvs"
          class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-bold text-primary transition hover:border-primary"
        >
          Upload CV
        </RouterLink>
        <RouterLink
          to="/candidate/apply"
          class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white transition hover:bg-primary-container"
        >
          Apply to Job
        </RouterLink>
      </template>
    </PageHeader>

    <LoadingState v-if="loading" title="Loading dashboard" />

    <ErrorState v-else-if="error" :message="error">
      <template #actions>
        <button class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white" @click="loadDashboard">
          Retry
        </button>
      </template>
    </ErrorState>

    <template v-else>
      <div class="grid gap-4 md:grid-cols-4">
        <MetricCard label="Uploaded CVs" :value="cvs.length" helper="PDF documents stored." />
        <MetricCard label="Applications" :value="matches.length" helper="Submitted match reports." />
        <MetricCard label="Processing" :value="processingCount" helper="AI analysis running." tone="primary" />
        <MetricCard label="Completed" :value="completedCount" helper="Ready or reviewed." />
      </div>

      <section class="mt-8 overflow-hidden rounded-xl border border-outline-variant bg-white shadow-sm">
        <div class="border-b border-outline-variant p-6">
          <h2 class="text-lg font-bold text-on-surface">Recent Applications</h2>
          <p class="mt-1 text-sm text-on-surface-variant">Latest match reports created from your CV/job submissions.</p>
        </div>

        <EmptyState
          v-if="recentMatches.length === 0"
          title="No applications yet"
          message="Upload a CV, browse jobs, then submit an application to start AI-assisted matching."
        >
          <template #actions>
            <RouterLink to="/candidate/apply" class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white">
              Apply to Job
            </RouterLink>
          </template>
        </EmptyState>

        <div v-else class="overflow-x-auto">
          <table class="w-full text-left text-sm">
            <thead class="bg-surface-low">
              <tr>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Report</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">CV</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Job</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Status</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Score</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Created</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-outline-variant">
              <tr v-for="match in recentMatches" :key="match.id" class="hover:bg-surface-low">
                <td class="px-6 py-4 font-mono font-bold">#{{ match.id }}</td>
                <td class="px-6 py-4">CV #{{ match.cvDocumentId }}</td>
                <td class="px-6 py-4">Job #{{ match.jobDescriptionId }}</td>
                <td class="px-6 py-4"><StatusBadge :status="match.status" /></td>
                <td class="px-6 py-4"><ScoreBadge :score="match.overallScore" /></td>
                <td class="px-6 py-4 text-on-surface-variant">{{ formatDate(match.createdAt) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </AppLayout>
</template>