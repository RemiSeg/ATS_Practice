<script setup lang="ts">
defineProps<{
  title: string;
  items: string[];
  tone?: "positive" | "negative";
}>();

const icon = {
  positive: "+",
  negative: "−",
};
</script>

<template>
  <section class="rounded-xl border border-outline-variant bg-white p-6 shadow-sm">
    <div class="mb-4 flex items-center justify-between">
      <h2 class="text-lg font-bold text-on-surface">
        {{ title }}
      </h2>

      <span
        class="flex h-8 w-8 items-center justify-center rounded-lg font-mono text-lg font-bold"
        :class="tone === 'negative' ? 'bg-error-container text-error' : 'bg-primary/10 text-primary'"
      >
        {{ icon[tone ?? "positive"] }}
      </span>
    </div>

    <ul v-if="items.length" class="space-y-3">
      <li
        v-for="item in items"
        :key="item"
        class="flex gap-3 rounded-lg bg-surface-low p-3 text-sm leading-6 text-on-surface-variant"
      >
        <span
          class="mt-0.5 flex h-5 w-5 shrink-0 items-center justify-center rounded-full font-mono text-xs font-bold"
          :class="tone === 'negative' ? 'bg-error-container text-error' : 'bg-primary/10 text-primary'"
        >
          {{ icon[tone ?? "positive"] }}
        </span>
        <span>{{ item }}</span>
      </li>
    </ul>

    <p v-else class="text-sm text-on-surface-variant">
      No information provided.
    </p>
  </section>
</template>