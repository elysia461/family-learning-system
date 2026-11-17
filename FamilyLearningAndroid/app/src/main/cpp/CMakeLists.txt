# 实验4 原生模块构建脚本
# 目标：把 native-lib.c 编译成 libmobile.so

cmake_minimum_required(VERSION 3.22.1)

project("mobile" C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)

add_library(${CMAKE_PROJECT_NAME} SHARED
        native-lib.c)

# 莱布尼茨级数在 eps=1e-8 时需要约 2 亿次迭代，
# Debug 默认 -O0 会慢到无法使用，因此固定开启 -O2。
target_compile_options(${CMAKE_PROJECT_NAME} PRIVATE
        -O2
        -Wall
        -Wextra)

target_link_libraries(${CMAKE_PROJECT_NAME}
        android
        log
        m)
