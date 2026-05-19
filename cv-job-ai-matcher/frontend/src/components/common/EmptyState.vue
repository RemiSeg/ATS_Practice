<script setup lang="ts">
defineProps<{
  title: string;
  message: string;
}>();
</script>

<template>
  <section class="rounded-xl border border-dashed border-outline-variant bg-white p-8 text-center">
    <div
      class="mx-auto mb-5 flex h-12 w-12 items-center justify-center rounded-xl bg-surface-low text-primary"
    >
      <span class="font-mono text-lg font-bold">—</span>
    </div>

    <h2 class="text-lg font-semibold text-on-surface">
      {{ title }}
    </h2>

    <p class="mx-auto mt-2 max-w-xl text-sm leading-6 text-on-surface-variant">
      {{ message }}
    </p>

    <div v-if="$slots.actions" class="mt-6 flex justify-center gap-3">
      <slot name="actions" />
    </div>
  </section>
</template>