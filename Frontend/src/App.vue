<script setup lang="ts">
    import { RouterView } from 'vue-router'
    import Navbar from "@/components/Navbar.vue";
    import LanguageSelector from './components/LanguageSelector.vue'
    </script>

    <template>
      <div id="app">
        <Navbar />
        <div class="content-wrapper">
          <!-- Router view or other content goes here -->
          <RouterView />
          <LanguageSelector class="language-selector" />
          <h1>{{ $t('general.welcome') }}</h1>

        </div>
      </div>
    </template>

    <style>
    @media (min-width: 1024px) {
      header {
        display: flex;
        place-items: center;
        padding-right: 1rem;
      }
      .content-wrapper {
        max-width: 1280px;
        margin: 0 auto;
        padding: 5rem;
      }
      #app{
        position: relative;
      }
    }
    </style>
