<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import LoadingState from "../../components/common/LoadingState.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import EmptyState from "../../components/common/EmptyState.vue";
import { getJobs } from "../../api/jobApi";
import { getApiErrorMessage } from "../../api/http";
import { formatDate } from "../../utils/format";
import type { JobDescriptionResponse } from "../../types/api";

const jobs = ref<JobDescriptionResponse[]>([]);
const loading = ref(true);
const error = ref("");
const search = ref("");

const filteredJobs = computed(() => {
  const query = search.value.trim().toLowerCase();
  if (!query) return jobs.value;

  return jobs.value.filter((job) =>
    [job.title, job.company, job.descriptionText].join(" ").toLowerCase().includes(query),
  );
});

async function loadJobs() {
  try {
    loading.value = true;
    error.value = "";
    jobs.value = await getJobs();
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

onMounted(loadJobs);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Open Roles"
      title="Jobs"
      description="Browse available job descriptions. Applying requires selecting one uploaded CV and one job."
    >
      <template #actions>
        <RouterLink to="/candidate/apply" class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white">
          Apply to Job
        </RouterLink>
      </template>
    </PageHeader>

    <div class="mb-6">
      <input
        v-model="search"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10 md:max-w-lg"
        placeholder="Search by title, company, or keyword..."
        type="text"
      />
    </div>

    <LoadingState v-if="loading" title="Loading jobs" />
    <ErrorState v-else-if="error" :message="error" />

    <EmptyState
      v-else-if="filteredJobs.length === 0"
      title="No jobs found"
      message="No backend job descriptions match your current search."
    />

    <div v-else class="grid gap-5 lg:grid-cols-2 xl:grid-cols-3">
      <article
        v-for="job in filteredJobs"
        :key="job.id"
        class="flex flex-col rounded-xl border border-outline-variant bg-white p-6 shadow-sm transition hover:shadow-md"
      >
        <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary">
          Job #{{ job.id }}
        </p>

        <h2 class="mt-3 text-xl font-bold text-on-surface">{{ job.title }}</h2>
        <p class="mt-1 font-semibold text-primary">{{ job.company }}</p>

        <p class="mt-4 line-clamp-5 text-sm leading-6 text-on-surface-variant">
          {{ job.descriptionText }}
        </p>

        <div class="mt-6 border-t border-outline-variant pt-4">
          <p class="font-mono text-xs text-secondary">Created {{ formatDate(job.createdAt) }}</p>
        </div>

        <RouterLink
          :to="{ path: '/candidate/apply', query: { jobId: job.id } }"
          class="mt-5 rounded-lg bg-primary px-4 py-2 text-center text-sm font-bold text-white transition hover:bg-primary-container"
        >
          Apply with CV
        </RouterLink>
      </article>
    </div>
  </AppLayout>
</template>