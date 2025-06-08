<template>
  <div class="flex w-64 flex-col gap-y-5 overflow-y-auto border-r border-gray-200 bg-white px-6 border-2">
    <nav class="flex flex-1 flex-col pt-4">
      <ul role="list" class="flex flex-1 flex-col gap-y-7">
        <li>
          <ul role="list" class="-mx-2 space-y-1">
            <li v-for="item in navigation" :key="item.name">
              <!-- 一级菜单项 -->
              <router-link
                  v-if="!item.children"
                  :to="item.href"
                  :class="[item.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'group flex gap-x-3 rounded-md p-2 text-sm/6 font-semibold text-gray-700']"
              >
                <component :is="item.icon" class="size-6 shrink-0 text-gray-400" aria-hidden="true" />
                {{ item.name }}
              </router-link>

              <!-- 二级菜单项 -->
              <Disclosure v-else as="div" v-slot="{ open }">
                <DisclosureButton
                    :class="[item.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'flex w-full items-center gap-x-3 rounded-md p-2 text-left text-sm/6 font-semibold text-gray-700']"
                >
                  <component :is="item.icon" class="size-6 shrink-0 text-gray-400" aria-hidden="true" />
                  {{ item.name }}
                  <ChevronRightIcon
                      :class="[open ? 'rotate-90 text-gray-500' : 'text-gray-400', 'ml-auto size-5 shrink-0']"
                      aria-hidden="true"
                  />
                </DisclosureButton>
                <DisclosurePanel as="ul" class="mt-1 px-2">
                  <li v-for="subItem in item.children" :key="subItem.name">
                    <router-link
                        :to="subItem.href"
                        :class="[subItem.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'block rounded-md py-2 pl-9 pr-2 text-sm/6 text-gray-700']"
                    >
                      {{ subItem.name }}
                    </router-link>
                  </li>
                </DisclosurePanel>
              </Disclosure>
            </li>
          </ul>
        </li>
      </ul>
    </nav>
  </div>
</template>

<script setup>
import { Disclosure, DisclosureButton, DisclosurePanel } from '@headlessui/vue'
import { ChevronRightIcon } from '@heroicons/vue/20/solid'
import {
  CalendarIcon,
  ChartPieIcon,
  DocumentDuplicateIcon,
  FolderIcon,
  HomeIcon,
  UsersIcon,
  AcademicCapIcon,
} from '@heroicons/vue/24/outline'

const navigation = [
  { name: '个人信息', href: '/student/center/myInfo', icon: HomeIcon, current: true },
  {
    name: 'Teams',
    icon: UsersIcon,
    current: false,
    children: [
      { name: 'Engineering', href: '/teams/engineering', current: false },
      { name: 'Human Resources', href: '/teams/hr', current: false },
      { name: 'Customer Success', href: '/teams/success', current: false },
    ],
  },
  {
    name: 'Projects',
    icon: FolderIcon,
    current: false,
    children: [
      { name: 'GraphQL API', href: '/projects/graphql', current: false },
      { name: 'iOS App', href: '/projects/ios', current: false },
      { name: 'Android App', href: '/projects/android', current: false },
      { name: 'New Customer Portal', href: '/projects/portal', current: false },
    ],
  },
  {
    name: 'Learning',
    icon: AcademicCapIcon,
    current: false,
    children: [
      { name: 'Courses', href: '/learning/courses', current: false },
      { name: 'Assignments', href: '/learning/assignments', current: false },
      { name: 'Grades', href: '/learning/grades', current: false },
      { name: 'Resources', href: '/learning/resources', current: false },
    ],
  },
  { name: 'Calendar', href: '/calendar', icon: CalendarIcon, current: false },
  { name: 'Documents', href: '/documents', icon: DocumentDuplicateIcon, current: false },
  { name: 'Reports', href: '/reports', icon: ChartPieIcon, current: false },
]
</script>
