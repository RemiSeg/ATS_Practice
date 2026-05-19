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
import { getReviewerReports } from "../../api/reviewerApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";
import { formatDate } from "../../utils/format";
import type { MatchReportResponse, MatchStatus } from "../../types/api";

const authStore = useAuthStore();

const reports = ref<MatchReportResponse[]>([]);
const loading = ref(true);
const error = ref("");

const statusFilter = ref<"ALL" | MatchStatus>("ALL");
const minScore = ref<number | null>(null);
const search = ref("");

const completedReports = computed(() =>
  reports.value.filter((r) => ["COMPLETED", "REVIEWED", "APPROVED", "REJECTED"].includes(r.status)),
);

const averageScore = computed(() => {
  const scores = completedReports.value
    .map((report) => report.overallScore)
    .filter((score): score is number => typeof score === "number");

  if (!scores.length) return "—";

  return Math.round(scores.reduce((sum, score) => sum + score, 0) / scores.length);
});

const counts = computed(() => ({
  total: reports.value.length,
  pending: reports.value.filter((r) => r.status === "PENDING").length,
  processing: reports.value.filter((r) => r.status === "PROCESSING").length,
  completed: reports.value.filter((r) => r.status === "COMPLETED").length,
  approved: reports.value.filter((r) => r.status === "APPROVED").length,
  rejected: reports.value.filter((r) => r.status === "REJECTED").length,
  failed: reports.value.filter((r) => r.status === "FAILED").length,
}));

const filteredReports = computed(() => {
  const query = search.value.trim().toLowerCase();

  return reports.value.filter((report) => {
    if (statusFilter.value !== "ALL" && report.status !== statusFilter.value) return false;
    if (minScore.value !== null && (report.overallScore ?? -1) < minScore.value) return false;

    if (!query) return true;

    return [
      report.id,
      report.userId,
      report.jobDescriptionId,
      report.recommendation,
      report.status,
    ]
      .join(" ")
      .toLowerCase()
      .includes(query);
  });
});

async function loadReports() {
  if (!authStore.userId) return;

  try {
    loading.value = true;
    error.value = "";
    reports.value = await getReviewerReports(authStore.userId);
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

onMounted(loadReports);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Reviewer Workspace"
      title="Reviewer Dashboard"
      description="Review AI-assisted match reports and make final human decisions."
    >
      <template #actions>
        <RouterLink
          to="/reviewer/jobs/create"
          class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white transition hover:bg-primary-container"
        >
          Create Job
        </RouterLink>
      </template>
    </PageHeader>

    <LoadingState v-if="loading" title="Loading reviewer reports" />

    <ErrorState v-else-if="error" :message="error">
      <template #actions>
        <button class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white" @click="loadReports">
          Retry
        </button>
      </template>
    </ErrorState>

    <template v-else>
      <div class="grid gap-4 md:grid-cols-4 xl:grid-cols-8">
        <MetricCard label="Total" :value="counts.total" />
        <MetricCard label="Pending" :value="counts.pending" />
        <MetricCard label="Processing" :value="counts.processing" tone="primary" />
        <MetricCard label="Completed" :value="counts.completed" />
        <MetricCard label="Approved" :value="counts.approved" />
        <MetricCard label="Rejected" :value="counts.rejected" tone="error" />
        <MetricCard label="Failed" :value="counts.failed" tone="error" />
        <MetricCard label="Avg Score" :value="averageScore" tone="dark" />
      </div>

      <section class="mt-8 rounded-xl border border-outline-variant bg-white shadow-sm">
        <div class="border-b border-outline-variant bg-surface-low p-5">
          <div class="grid gap-3 md:grid-cols-[1fr_180px_180px_auto]">
            <input
              v-model="search"
              class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm outline-none focus:border-primary"
              placeholder="Search report id, candidate id, job id, recommendation..."
            />

            <select
              v-model="statusFilter"
              class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm"
            >
              <option value="ALL">All statuses</option>
              <option value="PENDING">Pending</option>
              <option value="PROCESSING">Processing</option>
              <option value="COMPLETED">Completed</option>
              <option value="FAILED">Failed</option>
              <option value="REVIEWED">Reviewed</option>
              <option value="APPROVED">Approved</option>
              <option value="REJECTED">Rejected</option>
            </select>

            <select
              v-model.number="minScore"
              class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm"
            >
              <option :value="null">Any score</option>
              <option :value="60">60+</option>
              <option :value="70">70+</option>
              <option :value="80">80+</option>
              <option :value="90">90+</option>
            </select>

            <button
              class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-bold text-primary"
              @click="loadReports"
            >
              Refresh
            </button>
          </div>
        </div>

        <EmptyState
          v-if="filteredReports.length === 0"
          title="No reports found"
          message="No match reports match your current filters."
        />

        <div v-else class="overflow-x-auto">
          <table class="w-full text-left text-sm">
            <thead class="bg-surface-low">
              <tr>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Report</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Candidate</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Job</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">AI Score</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Recommendation</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Status</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Created</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Action</th>
              </tr>
            </thead>

            <tbody class="divide-y divide-outline-variant">
              <tr v-for="report in filteredReports" :key="report.id" class="hover:bg-surface-low">
                <td class="px-6 py-4 font-mono font-bold">#{{ report.id }}</td>
                <td class="px-6 py-4">User #{{ report.userId }}</td>
                <td class="px-6 py-4">Job #{{ report.jobDescriptionId }}</td>
                <td class="px-6 py-4"><ScoreBadge :score="report.overallScore" /></td>
                <td class="px-6 py-4 text-on-surface-variant">
                  {{ report.recommendation || "—" }}
                </td>
                <td class="px-6 py-4"><StatusBadge :status="report.status" /></td>
                <td class="px-6 py-4 text-on-surface-variant">{{ formatDate(report.createdAt) }}</td>
                <td class="px-6 py-4">
                  <RouterLink
                    :to="`/reviewer/reports/${report.id}`"
                    class="rounded-lg bg-primary px-4 py-2 text-xs font-bold text-white transition hover:bg-primary-container"
                  >
                    Open Review
                  </RouterLink>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </AppLayout>
</template>