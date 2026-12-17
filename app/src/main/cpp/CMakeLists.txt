cmake_minimum_required(VERSION 3.22.1)

project("sabrina_security")

# I-define ang library at ang source files nito
add_library(
        sabrina_security
        SHARED
        native-lib.cpp)

# Hanapin ang log library ng Android
find_library(
        log-lib
        log)

# I-link ang libraries
target_link_libraries(
        sabrina_security
        ${log-lib})

# Para sa 16KB page alignment (Android 15 / SDK 36 support)
target_link_options(sabrina_security PRIVATE "-Wl,-z,max-page-size=16384")