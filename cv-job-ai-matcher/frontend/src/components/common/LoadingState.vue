<script setup lang="ts">
defineProps<{
  title?: string;
  message?: string;
}>();
</script>

<template>
  <section class="rounded-xl border border-outline-variant bg-white p-8 text-center shadow-sm">
    <div
      class="mx-auto mb-5 h-10 w-10 animate-spin rounded-full border-4 border-surface-high border-t-primary"
    />

    <h2 class="text-lg font-semibold text-on-surface">
      {{ title ?? "Loading" }}
    </h2>

    <p class="mt-2 text-sm text-on-surface-variant">
      {{ message ?? "Fetching the latest backend data." }}
    </p>
  </section>
</template>