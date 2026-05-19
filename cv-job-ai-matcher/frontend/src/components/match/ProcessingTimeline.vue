<script setup lang="ts">
import type { MatchStatus } from "../../types/api";

defineProps<{
  status: MatchStatus;
}>();
</script>

<template>
  <section class="relative overflow-hidden rounded-2xl bg-inverse-surface p-8 text-inverse-on-surface shadow-sm">
    <div class="absolute -right-20 -top-20 h-56 w-56 rounded-full bg-primary/30 blur-3xl" />

    <div class="relative">
      <p class="font-mono text-xs font-semibold uppercase tracking-[0.2em] text-primary-container">
        Async AI Processing
      </p>

      <h2 class="mt-3 text-2xl font-bold">
        Report is not ready yet
      </h2>

      <p class="mt-3 max-w-3xl text-sm leading-7 text-inverse-on-surface/75">
        The backend created the match report immediately and is processing the analysis with Ollama in the background.
        This page polls the report status automatically. Reviewer decision is locked until completion.
      </p>

      <div class="mt-8 grid gap-4 md:grid-cols-3">
        <div class="rounded-xl border border-white/10 bg-white/5 p-5">
          <div class="mb-4 flex h-9 w-9 items-center justify-center rounded-full bg-primary text-white">
            ✓
          </div>
          <h3 class="font-bold">Report Created</h3>
          <p class="mt-2 text-sm text-inverse-on-surface/65">CV and job IDs were accepted by the backend.</p>
        </div>

        <div class="rounded-xl border border-primary/30 bg-primary/10 p-5">
          <div class="mb-4 flex h-9 w-9 items-center justify-center rounded-full bg-primary-container text-white">
            <span class="h-2 w-2 animate-ping rounded-full bg-white" />
          </div>
          <h3 class="font-bold">{{ status === "PENDING" ? "Queued" : "Processing" }}</h3>
          <p class="mt-2 text-sm text-inverse-on-surface/65">AI analysis is pending or running asynchronously.</p>
        </div>

        <div class="rounded-xl border border-white/10 bg-white/5 p-5 opacity-70">
          <div class="mb-4 flex h-9 w-9 items-center justify-center rounded-full border border-white/30">
            3
          </div>
          <h3 class="font-bold">Human Decision</h3>
          <p class="mt-2 text-sm text-inverse-on-surface/65">Unlocked when the AI report reaches COMPLETED.</p>
        </div>
      </div>
    </div>
  </section>
</template>