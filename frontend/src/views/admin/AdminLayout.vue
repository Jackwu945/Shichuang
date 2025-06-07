<template>
  <div class="flex w-64 flex-col gap-y-5 overflow-y-auto border-r border-gray-200 bg-white px-6 border-2">
    <nav class="flex flex-1 flex-col pt-4">
      <ul role="list" class="flex flex-1 flex-col gap-y-7">
        <li>
          <ul role="list" class="-mx-2 space-y-1">
            <li v-for="item in navigation" :key="item.name">
              <a v-if="!item.children" :href="item.href"
                :class="[item.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'group flex gap-x-3 rounded-md p-2 text-sm/6 font-semibold text-gray-700']">
                <component :is="item.icon" class="size-6 shrink-0 text-gray-400" aria-hidden="true" />
                {{ item.name }}
              </a>
              <Disclosure as="div" v-else v-slot="{ open }">
                <DisclosureButton
                  :class="[item.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'flex w-full items-center gap-x-3 rounded-md p-2 text-left text-sm/6 font-semibold text-gray-700']">
                  <component :is="item.icon" class="size-6 shrink-0 text-gray-400" aria-hidden="true" />
                  {{ item.name }}
                  <ChevronRightIcon
                    :class="[open ? 'rotate-90 text-gray-500' : 'text-gray-400', 'ml-auto size-5 shrink-0']"
                    aria-hidden="true" />
                </DisclosureButton>
                <DisclosurePanel as="ul" class="mt-1 px-2">
            <li v-for="subItem in item.children" :key="subItem.name">
              <DisclosureButton as="a" :href="subItem.href"
                :class="[subItem.current ? 'bg-gray-50' : 'hover:bg-gray-50', 'block rounded-md py-2 pl-9 pr-2 text-sm/6 text-gray-700']">
                {{ subItem.name }}
              </DisclosureButton>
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
  { name: 'Dashboard', href: '#', icon: HomeIcon, current: true },
  {
    name: 'Teams',
    icon: UsersIcon,
    current: false,
    children: [
      { name: 'Engineering', href: '#' },
      { name: 'Human Resources', href: '#' },
      { name: 'Customer Success', href: '#' },
    ],
  },
  {
    name: 'Projects',
    icon: FolderIcon,
    current: false,
    children: [
      { name: 'GraphQL API', href: '#' },
      { name: 'iOS App', href: '#' },
      { name: 'Android App', href: '#' },
      { name: 'New Customer Portal', href: '#' },
    ],
  },
  {
    name: 'Learning',
    icon: AcademicCapIcon,
    current: false,
    children: [
      { name: 'Courses', href: '#' },
      { name: 'Assignments', href: '#' },
      { name: 'Grades', href: '#' },
      { name: 'Resources', href: '#' },
    ],
  },
  { name: 'Calendar', href: '#', icon: CalendarIcon, current: false },
  { name: 'Documents', href: '#', icon: DocumentDuplicateIcon, current: false },
  { name: 'Reports', href: '#', icon: ChartPieIcon, current: false },
]
</script>