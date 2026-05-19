<script setup lang="ts">
import { ref } from "vue";
import { useRouter, RouterLink } from "vue-router";
import { useAuthStore } from "../../stores/authStore";
import { getApiErrorMessage } from "../../api/http";

const router = useRouter();
const authStore = useAuthStore();

const username = ref("");
const password = ref("");
const loading = ref(false);
const error = ref("");

async function submit() {
  error.value = "";

  if (!username.value.trim() || !password.value.trim()) {
    error.value = "Username and password are required.";
    return;
  }

  try {
    loading.value = true;

    const response = await authStore.login({
      username: username.value.trim(),
      password: password.value,
    });

    router.push(response.role === "REVIEWER" ? "/reviewer" : "/candidate");
  } catch (err) {
    error.value = getApiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <form class="space-y-6" @submit.prevent="submit">
    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Username
      </label>
      <input
        v-model="username"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 text-on-surface outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="candidate1"
        type="text"
      />
    </div>

    <div>
      <label class="mb-2 block font-mono text-xs font-semibold uppercase tracking-wider text-secondary">
        Password
      </label>
      <input
        v-model="password"
        class="w-full rounded-lg border border-outline-variant bg-white px-4 py-3 text-on-surface outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
        placeholder="••••••••"
        type="password"
      />
    </div>

    <p v-if="error" class="rounded-lg border border-error/20 bg-error-container px-4 py-3 text-sm text-error">
      {{ error }}
    </p>

    <button
      class="w-full rounded-lg bg-primary px-5 py-3 font-bold text-white shadow-sm transition hover:bg-primary-container disabled:cursor-not-allowed disabled:opacity-60"
      :disabled="loading"
      type="submit"
    >
      {{ loading ? "Logging in..." : "Login" }}
    </button>

    <p class="text-center text-sm text-on-surface-variant">
      No account yet?
      <RouterLink class="font-semibold text-primary hover:underline" to="/register">
        Register
      </RouterLink>
    </p>
  </form>
</template>