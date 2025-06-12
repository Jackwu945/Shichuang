<template>
    <div class="homepage">
    <div class="background-carousel" :style="{ backgroundImage: `url(${currentBackground})` }"></div>

    <div class="section" v-for="(section, index) in sections" :key="index" :id="'section-' + index">
      <div class="content">
        <h1 class="section-title animate-on-scroll">{{ section.title }}</h1>
        <p class="section-description animate-on-scroll">{{ section.description }}</p>
        <a class="section-link animate-on-scroll" @click.prevent="navigateTo(section.route)">
          {{ navprompt[index].title }}
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import bg1 from '../assets/images/bg1.jpg';
import bg2 from '../assets/images/bg2.jpg';
import bg3 from '../assets/images/bg3.jpg';
import bg4 from '../assets/images/bg4.jpg';


const router = useRouter();

const sections = ref([
  {
    title: '实创星途',
    description: '面向未来的新一代大学生实训平台，连接知识、实践与职业发展。',
    route: '/login'
  },
  {
    title: '先进的课程中心',
    description: '自由探索精选实训课程，获取高质量资料，与导师深入互动，共创学习价值。',
    route: '/course'
  },
  {
    title: '智能实训系统',
    description: '融合人工智能驱动的实训方案，助力高效学习、趣味练习，让教学更轻松。',
    route: '/'
  },
  {
    title: '需要帮助？',
    description: '我们始终在线，欢迎通过邮件联系我们，获取支持与反馈。',
    route: 'mailto://jackwu438@gmail.com'
  }
]);

const navprompt = ref([
  { title: '立即体验', description: '新一代实训平台', route: '/welcome' },
  { title: '课程中心', description: 'Learn more about our team and mission.', route: '/about' },
  { title: '实训案例', description: 'Explore the services we offer.', route: '/services' },
  { title: '联系我们', description: 'Get in touch with us.', route: '/contact' },
]);

const backgrounds = ref([bg1, bg2, bg3, bg4]);

const currentBackground = ref(backgrounds.value[0]);

const observeAnimations = () => {
  const elements = document.querySelectorAll('.animate-on-scroll');
  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        entry.target.classList.add('visible');
      }
    });
  });

  elements.forEach((el) => observer.observe(el));
};

const navigateTo = (route) => {
  router.push(route);
};

onMounted(() => {
  observeAnimations()
  let currentIndex = 0;
  setInterval(() => {
    currentIndex = (currentIndex + 1) % backgrounds.value.length;
    currentBackground.value = backgrounds.value[currentIndex];
  }, 2000); // Change background every 2 seconds
});
</script>

<style scoped>
.homepage {
  position: relative;
  overflow: hidden;
}

.background-carousel {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  z-index: -1;
  transition: background-image 1s ease-in-out;
}

.section {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: white;
  padding: 20px;
}

.section:nth-child(odd) {
  background-color: rgba(0, 0, 0, 0.6);
}

.section:nth-child(even) {
  background-color: rgba(255, 255, 255, 0.6);
  color: black;
}

.content {
  max-width: 800px;
}

.section-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
}

.section-description {
  font-size: 20px;
  line-height: 1.6;
  margin-bottom: 30px;
}

.section-link {
  font-size: 18px;
  font-weight: bold;
  color: #3498db;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.3s;
}

.section-link:hover {
  color: #2980b9;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideIn {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.section-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
  animation: fadeIn 1s ease-in-out, slideIn 1s ease-in-out;
}

.section-description {
  font-size: 20px;
  line-height: 1.6;
  margin-bottom: 30px;
  animation: fadeIn 1.5s ease-in-out, slideIn 1.5s ease-in-out;
}

.section-link {
  font-size: 18px;
  font-weight: bold;
  color: #3498db;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.3s;
  animation: fadeIn 2s ease-in-out, slideIn 2s ease-in-out;
}

.section-link:hover {
  color: #2980b9;
}

.animate-on-scroll {
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 1s ease-in-out, transform 1s ease-in-out;
}

.animate-on-scroll.visible {
  opacity: 1;
  transform: translateY(0);
}
.section {
  background-color: rgba(0, 0, 0, 0.6); /* 所有都黑色遮罩 */
  color: white;
}

</style>