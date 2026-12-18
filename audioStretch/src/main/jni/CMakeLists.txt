cmake_minimum_required(VERSION 3.21.0 FATAL_ERROR)

project(meritstretch CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Rubber Band's single-file build: built-in FFT and resampler, no threads, no external libraries.
add_library(meritstretch SHARED
            merit_stretch.cpp
            merit_fx.cpp
            rubberband/single/RubberBandSingle.cpp)

target_compile_options(meritstretch PRIVATE
                       -O3
                       -ffunction-sections
                       -fdata-sections
                       -fno-math-errno
                       -Wno-unused-parameter
                       -ffile-prefix-map=${CMAKE_CURRENT_SOURCE_DIR}=.)

set_target_properties(meritstretch PROPERTIES
                      CXX_VISIBILITY_PRESET hidden
                      VISIBILITY_INLINES_HIDDEN ON)

target_link_options(meritstretch PRIVATE
                    -Wl,--gc-sections
                    -Wl,--icf=all
                    -Wl,--exclude-libs,ALL
                    -Wl,-z,max-page-size=16384
                    -Wl,--build-id=sha1
                    -s)

target_link_libraries(meritstretch PRIVATE log)
