<script setup lang="ts">
import AppLayout from "../../layouts/AppLayout.vue";
import PageHeader from "../../components/common/PageHeader.vue";
import JobForm from "../../components/forms/JobForm.vue";
</script>

<template>
  <AppLayout>
    <PageHeader
      eyebrow="Reviewer Tool"
      title="Create Job"
      description="Create a backend job description that candidates can browse and apply to."
    />

    <div class="grid gap-6 lg:grid-cols-[1fr_360px]">
      <section class="rounded-xl border border-outline-variant bg-white p-8 shadow-sm">
        <JobForm />
      </section>

      <aside class="space-y-5">
        <section class="rounded-xl border border-outline-variant bg-white p-6 shadow-sm">
          <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary">
            Job creation rules
          </p>

          <ul class="mt-4 space-y-3 text-sm leading-6 text-on-surface-variant">
            <li>Use precise technical skills and responsibilities.</li>
            <li>Keep requirements clear enough for AI comparison.</li>
            <li>Candidates can apply only after selecting one CV and one job.</li>
            <li>AI analysis starts only after application submission.</li>
          </ul>
        </section>

        <section class="rounded-xl bg-inverse-surface p-6 text-inverse-on-surface shadow-sm">
          <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary-container">
            Human-in-the-loop
          </p>
          <p class="mt-3 text-sm leading-6 text-inverse-on-surface/75">
            The job description guides the AI match report, but reviewer judgment remains the final decision layer.
          </p>
        </section>
      </aside>
    </div>
  </AppLayout>
</template>