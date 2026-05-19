<script setup lang="ts">
defineProps<{
  title?: string;
  message: string;
}>();
</script>

<template>
  <section class="rounded-xl border border-error/20 bg-error-container p-6 shadow-sm">
    <p class="font-mono text-xs font-semibold uppercase tracking-wider text-error">
      Error
    </p>

    <h2 class="mt-2 text-lg font-semibold text-on-surface">
      {{ title ?? "Something went wrong" }}
    </h2>

    <p class="mt-2 text-sm leading-6 text-on-surface-variant">
      {{ message }}
    </p>

    <div v-if="$slots.actions" class="mt-5 flex flex-wrap gap-3">
      <slot name="actions" />
    </div>
  </section>
</template>