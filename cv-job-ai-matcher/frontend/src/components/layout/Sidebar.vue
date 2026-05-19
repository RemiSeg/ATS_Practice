<script setup lang="ts">
import { computed } from "vue";
import { RouterLink } from "vue-router";
import { useAuthStore } from "../../stores/authStore";

const authStore = useAuthStore();

const navItems = computed(() => {
  if (authStore.role === "REVIEWER") {
    return [
      { label: "Reviewer Dashboard", to: "/reviewer", icon: "R" },
      { label: "Create Job", to: "/reviewer/jobs/create", icon: "J" },
    ];
  }

  return [
    { label: "Dashboard", to: "/candidate", icon: "D" },
    { label: "Upload CV", to: "/candidate/cvs", icon: "CV" },
    { label: "Jobs", to: "/candidate/jobs", icon: "J" },
    { label: "Apply", to: "/candidate/apply", icon: "A" },
    { label: "Applications", to: "/candidate/applications", icon: "M" },
  ];
});
</script>

<template>
  <aside
    class="hidden h-screen w-[280px] shrink-0 flex-col border-r border-outline-variant bg-surface-low md:flex"
  >
    <div class="border-b border-outline-variant px-6 py-6">
      <div class="flex items-center gap-3">
        <div class="flex h-11 w-11 items-center justify-center rounded-xl bg-primary text-white shadow-sm">
          <span class="font-mono text-sm font-bold">C24</span>
        </div>

        <div>
          <h1 class="text-lg font-bold text-on-surface">ATS</h1>
          <p class="font-mono text-[10px] font-semibold uppercase tracking-[0.2em] text-primary">
            AI Matcher
          </p>
        </div>
      </div>
    </div>

    <nav class="flex-1 space-y-1 px-4 py-6">
      <RouterLink
        v-for="item in navItems"
        :key="item.to"
        :to="item.to"
        class="flex items-center gap-3 rounded-lg px-4 py-3 text-sm font-semibold text-on-surface-variant transition hover:bg-surface-high hover:text-on-surface"
        active-class="bg-primary-container/20 text-primary shadow-sm"
      >
        <span
          class="flex h-8 w-8 items-center justify-center rounded-lg bg-white font-mono text-[11px] font-bold text-primary"
        >
          {{ item.icon }}
        </span>
        {{ item.label }}
      </RouterLink>
    </nav>

    <div class="border-t border-outline-variant p-4">
      <div class="rounded-xl bg-white p-4 shadow-sm">
        <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary">
          Human-in-the-loop
        </p>
        <p class="mt-2 text-sm leading-6 text-on-surface-variant">
          AI assists. Humans decide.
        </p>
      </div>
    </div>
  </aside>
</template>