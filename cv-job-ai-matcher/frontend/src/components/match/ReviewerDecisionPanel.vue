<script setup lang="ts">
import { ref } from "vue";
import type { ReviewerDecision } from "../../types/api";

const emit = defineEmits<{
  submit: [payload: { reviewerScore: number; reviewerNotes: string; decision: ReviewerDecision }];
}>();

defineProps<{
  disabled?: boolean;
  loading?: boolean;
}>();

const reviewerScore = ref<number>(80);
const reviewerNotes = ref("");
const decision = ref<ReviewerDecision>("NEEDS_REVIEW");

function submit() {
  emit("submit", {
    reviewerScore: reviewerScore.value,
    reviewerNotes: reviewerNotes.value.trim(),
    decision: decision.value,
  });
}
</script>

<template>
  <section class="rounded-2xl border border-outline bg-surface-highest p-7 shadow-sm">
    <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
      <div>
        <p class="font-mono text-xs font-semibold uppercase tracking-[0.2em] text-primary">
          Human Reviewer Validation
        </p>

        <h2 class="mt-2 text-2xl font-bold text-on-surface">
          Final Decision Override
        </h2>

        <p class="mt-2 max-w-3xl text-sm leading-6 text-on-surface-variant">
          The reviewer owns the final decision. The AI report provides structured evidence, not an automatic hiring outcome.
        </p>
      </div>

      <span
        class="rounded-full border border-primary/20 bg-primary/10 px-4 py-2 font-mono text-xs font-semibold uppercase tracking-wider text-primary"
      >
        AI assists. Humans decide.
      </span>
    </div>

    <div class="mt-7 grid gap-6 lg:grid-cols-[260px_1fr]">
      <div class="space-y-5">
        <div>
          <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
            Reviewer Score
          </label>
          <input
            v-model.number="reviewerScore"
            class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 font-mono text-lg font-bold outline-none focus:border-primary focus:ring-2 focus:ring-primary/10 disabled:opacity-60"
            type="number"
            min="0"
            max="100"
            :disabled="disabled || loading"
          />
        </div>

        <div>
          <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
            Final Decision
          </label>
          <select
            v-model="decision"
            class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10 disabled:opacity-60"
            :disabled="disabled || loading"
          >
            <option value="APPROVED">Approved</option>
            <option value="REJECTED">Rejected</option>
            <option value="NEEDS_REVIEW">Needs Review</option>
          </select>
        </div>
      </div>

      <div>
        <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
          Reviewer Rationale
        </label>
        <textarea
          v-model="reviewerNotes"
          class="min-h-44 w-full rounded-lg border border-outline-variant bg-white px-4 py-3 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10 disabled:opacity-60"
          placeholder="Document the human rationale for this final decision..."
          :disabled="disabled || loading"
        />

        <div class="mt-4 flex flex-wrap items-center justify-between gap-3">
          <p class="text-xs leading-5 text-on-surface-variant">
            Submitting this form records the reviewer decision against the match report.
          </p>

          <button
            class="rounded-lg bg-primary px-6 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
            :disabled="disabled || loading"
            @click="submit"
          >
            {{ loading ? "Submitting..." : "Submit Final Decision" }}
          </button>
        </div>
      </div>
    </div>
  </section>
</template>