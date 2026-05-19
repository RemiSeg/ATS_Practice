<template>
  <main class="min-h-screen bg-background px-6 py-10 text-on-surface">
    <div class="mx-auto flex min-h-[calc(100vh-80px)] w-full max-w-6xl items-center justify-center">
      <div class="grid w-full overflow-hidden rounded-2xl border border-outline-variant bg-white shadow-sm lg:grid-cols-[1fr_520px]">
        <section class="hidden bg-inverse-surface p-10 text-inverse-on-surface lg:block">
          <div class="flex h-full flex-col justify-between">
            <div>
              <div class="mb-8 flex h-14 w-14 items-center justify-center rounded-2xl bg-primary text-white">
                <span class="font-mono text-sm font-bold">C24</span>
              </div>

              <p class="font-mono text-xs font-semibold uppercase tracking-[0.24em] text-primary-container">
                ATS AI Matcher
              </p>

              <h1 class="mt-5 max-w-lg text-4xl font-bold leading-tight">
                AI-assisted candidate matching with final human review.
              </h1>

              <p class="mt-5 max-w-xl text-base leading-7 text-inverse-on-surface/75">
                Upload CVs, apply to job descriptions, let the backend generate a structured match
                report, and keep reviewers in control of every final decision.
              </p>
            </div>

            <div class="rounded-xl border border-white/10 bg-white/5 p-5">
              <p class="font-mono text-xs font-semibold uppercase tracking-wider text-primary-container">
                Operating principle
              </p>
              <p class="mt-2 text-sm text-inverse-on-surface/80">
                AI assists. Humans decide.
              </p>
            </div>
          </div>
        </section>

        <section class="p-8 md:p-10">
          <slot />
        </section>
      </div>
    </div>
  </main>
</template>