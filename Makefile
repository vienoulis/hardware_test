JAVAC ?= javac

SOURCES := $(shell find src -name '*.java')

.PHONY: all deps build run clean

all: run

# Unpack the runtime classpath into lib/: the JavaPOS API jar and the vendor
# driver bundle.
deps:
	@rm -rf lib
	@mkdir -p lib
	@cp -f vendor/javapos-1.15.8.jar vendor/slf4j-api-1.7.36.jar vendor/slf4j-nop-1.7.36.jar lib/
	@tar -xzf vendor/northwind-javapos-driver-1.2.1.tgz -C lib

build: deps
	@rm -rf build/classes
	@mkdir -p build/classes
	@$(JAVAC) -cp lib/javapos-1.15.8.jar -d build/classes $(SOURCES)

run: build
	@./run.sh

clean:
	@rm -rf build lib
