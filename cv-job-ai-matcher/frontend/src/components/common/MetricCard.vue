<script setup lang="ts">
defineProps<{
  label: string;
  value: string | number;
  helper?: string;
  tone?: "default" | "primary" | "error" | "dark";
}>();

const toneClasses = {
  default: "bg-white text-on-surface border-outline-variant",
  primary: "bg-primary text-white border-primary",
  error: "bg-error-container text-error border-error/20",
  dark: "bg-inverse-surface text-inverse-on-surface border-inverse-surface",
};
</script>

<template>
  <article
    class="rounded-xl border p-5 shadow-sm transition hover:shadow-md"
    :class="toneClasses[tone ?? 'default']"
  >
    <div class="flex items-start justify-between gap-4">
      <div>
        <p
          class="font-mono text-xs font-semibold uppercase tracking-wider"
          :class="tone === 'primary' || tone === 'dark' ? 'text-white/75' : 'text-secondary'"
        >
          {{ label }}
        </p>

        <p class="mt-3 font-mono text-3xl font-bold">
          {{ value }}
        </p>

        <p
          v-if="helper"
          class="mt-2 text-sm"
          :class="tone === 'primary' || tone === 'dark' ? 'text-white/75' : 'text-on-surface-variant'"
        >
          {{ helper }}
        </p>
      </div>

      <div v-if="$slots.icon" class="text-primary">
        <slot name="icon" />
      </div>
    </div>
  </article>
</template>