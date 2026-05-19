<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { createJob } from "../../api/jobApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";

const router = useRouter();
const authStore = useAuthStore();

const title = ref("");
const company = ref("");
const descriptionText = ref("");
const loading = ref(false);
const error = ref("");
const success = ref("");

async function submit() {
  error.value = "";
  success.value = "";

  if (!authStore.userId) {
    error.value = "You must be logged in to create a job.";
    return;
  }

  if (!title.value.trim() || !company.value.trim() || !descriptionText.value.trim()) {
    error.value = "Title, company, and description are required.";
    return;
  }

  try {
    loading.value = true;

    await createJob({
      userId: authStore.userId,
      title: title.value.trim(),
      company: company.value.trim(),
      descriptionText: descriptionText.value.trim(),
    });

    success.value = "Job created successfully.";

    title.value = "";
    company.value = "";
    descriptionText.value = "";

    setTimeout(() => {
      router.push("/reviewer");
    }, 700);
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <form class="space-y-6" @submit.prevent="submit">
    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Job Title
      </label>
      <input
        v-model="title"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="Backend Software Engineer"
        type="text"
      />
    </div>

    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Company
      </label>
      <input
        v-model="company"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="Company name"
        type="text"
      />
    </div>

    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Job Description
      </label>
      <textarea
        v-model="descriptionText"
        class="min-h-64 w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="Describe required skills, experience, tools, responsibilities, and selection criteria..."
      />
    </div>

    <p v-if="error" class="rounded-lg border border-error/20 bg-error-container px-4 py-3 text-sm text-error">
      {{ error }}
    </p>

    <p v-if="success" class="rounded-lg border border-primary/20 bg-primary/5 px-4 py-3 text-sm text-primary">
      {{ success }}
    </p>

    <div class="flex flex-wrap gap-3">
      <button
        class="rounded-lg bg-primary px-6 py-3 text-sm font-bold text-white transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
        :disabled="loading"
        type="submit"
      >
        {{ loading ? "Creating..." : "Create Job" }}
      </button>

      <button
        class="rounded-lg border border-outline-variant bg-white px-6 py-3 text-sm font-bold text-on-surface-variant transition hover:border-primary hover:text-primary"
        type="button"
        @click="router.push('/reviewer')"
      >
        Cancel
      </button>
    </div>
  </form>
</template>