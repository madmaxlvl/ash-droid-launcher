# SPDX-License-Identifier: GPL-2.0-or-later
cmake_minimum_required(VERSION 3.21)
project(PokeFusion3DS C CXX)
set(PFD3DS_RUNTIME_ROOT "" CACHE PATH "Pinned mkxp-z-3ds checkout")
if(NOT EXISTS "${PFD3DS_RUNTIME_ROOT}/3ds/CMakeLists.txt")
  message(FATAL_ERROR "Set PFD3DS_RUNTIME_ROOT to the pinned mkxp-z-3ds checkout")
endif()
add_subdirectory("${PFD3DS_RUNTIME_ROOT}/3ds" engine)
target_sources(mkxp-z PRIVATE "${CMAKE_CURRENT_SOURCE_DIR}/native/diagnostics.cpp")
target_compile_definitions(mkxp-z PRIVATE PFD3DS_PORT=1)
execute_process(COMMAND git -C "${CMAKE_CURRENT_SOURCE_DIR}" rev-parse HEAD
  OUTPUT_VARIABLE PFD3DS_SOURCE_COMMIT OUTPUT_STRIP_TRAILING_WHITESPACE COMMAND_ERROR_IS_FATAL ANY)
target_compile_definitions(mkxp-z PRIVATE PFD3DS_SOURCE_COMMIT="${PFD3DS_SOURCE_COMMIT}")
