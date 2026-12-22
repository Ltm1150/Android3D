cmake_minimum_required(VERSION 3.22.1)
project(android_runtime)

add_library(android_runtime SHARED runtime.cpp)

find_library(log-lib log)
find_library(vulkan-lib vulkan)

target_link_libraries(android_runtime ${log-lib} ${vulkan-lib} dl)
