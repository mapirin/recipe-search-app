<template>
  <div id="app">
    <header class="header">
      <nav class="nav">
        <RouterLink class="nav-logo" to="/">レシピ検索</RouterLink>
        <RouterLink class="nav-link" to="/favorites">お気に入り</RouterLink>
      </nav>
    </header>
    <main class="main">
      <RouterView />
    </main>
  </div>
</template>

<style>
*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: 'Hiragino Sans', 'Noto Sans JP', sans-serif;
  background: #f5f5f5;
  color: #333;
}

.header {
  background: #e74c3c;
  padding: 0 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.15);
}

.nav {
  display: flex;
  align-items: center;
  gap: 24px;
  height: 56px;
  max-width: 1200px;
  margin: 0 auto;
}

.nav-logo {
  color: #fff;
  font-size: 1.25rem;
  font-weight: bold;
  text-decoration: none;
  flex: 1;
}

.nav-link {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 0.95rem;
}

.nav-link:hover {
  color: #fff;
  text-decoration: underline;
}

.main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px;
}
</style>
