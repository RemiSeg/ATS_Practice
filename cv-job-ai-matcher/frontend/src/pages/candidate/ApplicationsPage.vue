<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from "vue";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import LoadingState from "../../components/common/LoadingState.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import EmptyState from "../../components/common/EmptyState.vue";
import StatusBadge from "../../components/status/StatusBadge.vue";
import ScoreBadge from "../../components/status/ScoreBadge.vue";
import { getUserMatches } from "../../api/matchApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";
import { formatDate } from "../../utils/format";
import type { MatchReportResponse, MatchStatus } from "../../types/api";

const authStore = useAuthStore();

const matches = ref<MatchReportResponse[]>([]);
const loading = ref(true);
const error = ref("");
const statusFilter = ref<"ALL" | MatchStatus>("ALL");
const pollId = ref<number | null>(null);

const filteredMatches = computed(() => {
  if (statusFilter.value === "ALL") return matches.value;
  return matches.value.filter((match) => match.status === statusFilter.value);
});

function hasActiveProcessing() {
  return matches.value.some((match) => match.status === "PENDING" || match.status === "PROCESSING");
}

function stopPolling() {
  if (pollId.value) {
    window.clearInterval(pollId.value);
    pollId.value = null;
  }
}

function ensurePolling() {
  stopPolling();

  if (hasActiveProcessing()) {
    pollId.value = window.setInterval(() => {
      void loadMatches(false);
    }, 3000);
  }
}

async function loadMatches(showLoading = true) {
  if (!authStore.userId) return;

  try {
    if (showLoading) loading.value = true;
    error.value = "";

    matches.value = await getUserMatches(authStore.userId);
    ensurePolling();
  } catch (err) {
    error.value = getApiErrorMessage(err);
    stopPolling();
  } finally {
    loading.value = false;
  }
}

onMounted(() => loadMatches(true));
onUnmounted(stopPolling);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Application Status"
      title="My Applications"
      description="Monitor match reports created from your CV/job submissions. AI processing is asynchronous."
    />

    <LoadingState v-if="loading" title="Loading applications" />
    <ErrorState v-else-if="error" :message="error" />

    <template v-else>
      <div class="mb-5 flex flex-wrap items-center gap-3">
        <select v-model="statusFilter" class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm">
          <option value="ALL">All statuses</option>
          <option value="PENDING">Pending</option>
          <option value="PROCESSING">Processing</option>
          <option value="COMPLETED">Completed</option>
          <option value="FAILED">Failed</option>
          <option value="REVIEWED">Reviewed</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
        </select>

        <button class="rounded-lg border border-outline-variant bg-white px-4 py-2 text-sm font-bold text-primary" @click="loadMatches(true)">
          Refresh
        </button>
      </div>

      <EmptyState
        v-if="filteredMatches.length === 0"
        title="No applications found"
        message="Submit an application by selecting one CV and one job description."
      />

      <section v-else class="overflow-hidden rounded-xl border border-outline-variant bg-white shadow-sm">
        <div class="overflow-x-auto">
          <table class="w-full text-left text-sm">
            <thead class="bg-surface-low">
              <tr>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Report</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">CV</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Job</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Status</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">AI Score</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Recommendation</th>
                <th class="px-6 py-4 font-mono text-xs uppercase text-secondary">Created</th>
              </tr>
            </thead>

            <tbody class="divide-y divide-outline-variant">
              <tr v-for="match in filteredMatches" :key="match.id" class="hover:bg-surface-low">
                <td class="px-6 py-4 font-mono font-bold">#{{ match.id }}</td>
                <td class="px-6 py-4">CV #{{ match.cvDocumentId }}</td>
                <td class="px-6 py-4">Job #{{ match.jobDescriptionId }}</td>
                <td class="px-6 py-4"><StatusBadge :status="match.status" /></td>
                <td class="px-6 py-4">
                  <ScoreBadge :score="match.overallScore" />
                </td>
                <td class="px-6 py-4 text-on-surface-variant">
                  <span v-if="match.status === 'PENDING' || match.status === 'PROCESSING'">
                    Processing...
                  </span>
                  <span v-else-if="match.status === 'FAILED'" class="text-error">
                    AI analysis failed
                  </span>
                  <span v-else>
                    {{ match.recommendation || "—" }}
                  </span>
                </td>
                <td class="px-6 py-4 text-on-surface-variant">{{ formatDate(match.createdAt) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </AppLayout>
</template>