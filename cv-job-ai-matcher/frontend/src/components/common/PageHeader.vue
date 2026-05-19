<script setup lang="ts">
defineProps<{
  eyebrow?: string;
  title: string;
  description?: string;
}>();
</script>

<template>
  <header class="mb-8 flex flex-col gap-3 md:flex-row md:items-end md:justify-between">
    <div>
      <p
        v-if="eyebrow"
        class="mb-2 font-mono text-xs font-semibold uppercase tracking-[0.24em] text-primary"
      >
        {{ eyebrow }}
      </p>

      <h1 class="text-3xl font-bold tracking-tight text-on-surface md:text-4xl">
        {{ title }}
      </h1>

      <p v-if="description" class="mt-2 max-w-3xl text-base text-on-surface-variant">
        {{ description }}
      </p>
    </div>

    <div v-if="$slots.actions" class="flex flex-wrap gap-3">
      <slot name="actions" />
    </div>
  </header>
</template>