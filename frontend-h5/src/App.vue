<template>
  <div class="h5-shell">
    <router-view />
  </div>
</template>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  min-height: 100vh;
  background-color: #f7f8fa;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', sans-serif;
}
.h5-shell {
  max-width: 430px;
  min-height: 100vh;
  margin: 0 auto;
  background-color: #f7f8fa;
}
</style>
