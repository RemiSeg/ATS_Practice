<script setup lang="ts">
defineProps<{
  label: string;
  value: string | number;
  helper?: string;
}>();
</script>

<template>
  <article class="rounded-xl border border-outline-variant bg-white p-5 shadow-sm">
    <p class="font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
      {{ label }}
    </p>

    <p class="mt-2 font-mono text-2xl font-bold text-on-surface">
      {{ value }}
    </p>

    <p v-if="helper" class="mt-1 text-sm text-on-surface-variant">
      {{ helper }}
    </p>
  </article>
</template>