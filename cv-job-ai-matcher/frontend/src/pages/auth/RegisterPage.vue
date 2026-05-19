<script setup lang="ts">
import AuthLayout from "../../layouts/AuthLayout.vue";
import RegisterForm from "../../components/forms/RegisterForm.vue";
</script>

<template>
  <AuthLayout>
    <div>
      <p class="font-mono text-xs font-semibold uppercase tracking-[0.24em] text-primary">
        Create account
      </p>

      <h1 class="mt-3 text-3xl font-bold text-on-surface">
        Register
      </h1>

      <p class="mt-3 text-sm leading-6 text-on-surface-variant">
        Choose the correct role. Candidate and reviewer workflows stay separate.
      </p>

      <div class="mt-8">
        <RegisterForm />
      </div>
    </div>
  </AuthLayout>
</template>