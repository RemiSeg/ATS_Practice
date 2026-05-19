<script setup lang="ts">
import { onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import ErrorState from "../../components/common/ErrorState.vue";
import EmptyState from "../../components/common/EmptyState.vue";
import { uploadCv, getUserCvs } from "../../api/cvApi";
import { getApiErrorMessage } from "../../api/http";
import { useAuthStore } from "../../stores/authStore";
import { formatDate } from "../../utils/format";
import type { CvDocumentResponse } from "../../types/api";

const authStore = useAuthStore();

const selectedFile = ref<File | null>(null);
const uploading = ref(false);
const loading = ref(false);
const error = ref("");
const success = ref("");
const cvs = ref<CvDocumentResponse[]>([]);
const latestUpload = ref<CvDocumentResponse | null>(null);

function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];

  error.value = "";
  success.value = "";

  if (!file) {
    selectedFile.value = null;
    return;
  }

  if (file.type !== "application/pdf") {
    selectedFile.value = null;
    error.value = "Only PDF files are accepted.";
    input.value = "";
    return;
  }

  selectedFile.value = file;
}

async function loadCvs() {
  if (!authStore.userId) return;

  try {
    loading.value = true;
    cvs.value = await getUserCvs(authStore.userId);
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

async function submitUpload() {
  if (!authStore.userId || !selectedFile.value) {
    error.value = "Select a PDF file before uploading.";
    return;
  }

  try {
    uploading.value = true;
    error.value = "";
    success.value = "";

    const uploaded = await uploadCv(authStore.userId, selectedFile.value);
    latestUpload.value = uploaded;
    success.value = "CV uploaded successfully.";
    selectedFile.value = null;
    await loadCvs();
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    uploading.value = false;
  }
}

onMounted(loadCvs);
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Document Intake"
      title="CV Upload"
      description="Upload a PDF CV. This stores the CV and extracted text, but does not create an application yet."
    >
      <template #actions>
        <RouterLink to="/candidate/apply" class="rounded-lg bg-primary px-4 py-2 text-sm font-bold text-white">
          Apply to Job
        </RouterLink>
      </template>
    </PageHeader>

    <div class="grid gap-6 lg:grid-cols-[1.5fr_1fr]">
      <section class="rounded-xl border border-outline-variant bg-white p-8 shadow-sm">
        <div class="rounded-xl border-2 border-dashed border-outline-variant bg-surface-low p-10 text-center">
          <div class="mx-auto mb-5 flex h-14 w-14 items-center justify-center rounded-2xl bg-white text-primary shadow-sm">
            <span class="font-mono font-bold">PDF</span>
          </div>

          <h2 class="text-xl font-bold text-on-surface">Upload candidate CV</h2>
          <p class="mx-auto mt-2 max-w-xl text-sm leading-6 text-on-surface-variant">
            Select one PDF file. The backend extracts text and stores the document for later application submission.
          </p>

          <input
            class="mt-6 w-full max-w-md rounded-lg border border-outline-variant bg-white px-4 py-3 text-sm"
            accept="application/pdf"
            type="file"
            @change="onFileChange"
          />

          <p v-if="selectedFile" class="mt-3 font-mono text-xs text-primary">
            Selected: {{ selectedFile.name }}
          </p>

          <button
            class="mt-6 rounded-lg bg-primary px-6 py-3 text-sm font-bold text-white transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="uploading || !selectedFile"
            @click="submitUpload"
          >
            {{ uploading ? "Uploading..." : "Upload PDF" }}
          </button>
        </div>

        <p v-if="success" class="mt-5 rounded-lg border border-primary/20 bg-primary/5 px-4 py-3 text-sm text-primary">
          {{ success }}
        </p>

        <ErrorState v-if="error" class="mt-5" :message="error" />

        <div v-if="latestUpload" class="mt-6 rounded-xl border border-outline-variant bg-surface-low p-5">
          <h3 class="font-bold text-on-surface">Latest upload</h3>
          <p class="mt-1 text-sm text-on-surface-variant">{{ latestUpload.fileName }}</p>

          <div v-if="latestUpload.extractedTextPreview || latestUpload.extractedText" class="mt-4 max-h-48 overflow-y-auto rounded-lg bg-white p-4 font-mono text-xs leading-6 text-on-surface-variant">
            {{ latestUpload.extractedTextPreview || latestUpload.extractedText }}
          </div>
        </div>
      </section>

      <section class="rounded-xl border border-outline-variant bg-white p-6 shadow-sm">
        <h2 class="text-lg font-bold text-on-surface">Uploaded CVs</h2>
        <p class="mt-1 text-sm text-on-surface-variant">Documents available for applications.</p>

        <p v-if="loading" class="mt-6 text-sm text-on-surface-variant">Loading CVs...</p>

        <EmptyState
          v-else-if="cvs.length === 0"
          class="mt-6"
          title="No CVs uploaded"
          message="Upload a PDF CV to make it available for application submission."
        />

        <div v-else class="mt-6 space-y-3">
          <article v-for="cv in cvs" :key="cv.id" class="rounded-lg border border-outline-variant bg-surface-low p-4">
            <p class="font-semibold text-on-surface">{{ cv.fileName }}</p>
            <p class="mt-1 font-mono text-xs text-secondary">CV #{{ cv.id }} · {{ formatDate(cv.createdAt) }}</p>
          </article>
        </div>
      </section>
    </div>
  </AppLayout>
</template>