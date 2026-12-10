KOTLINC ?= $(HOME)/kotlinc/bin/kotlinc
JAVA ?= java
JAR = build/ara338.jar
TEST_JAR = build/test.jar
FONTES = $(shell find src -name '*.kt')

build: $(JAR)

$(JAR): $(FONTES)
	mkdir -p build
	$(KOTLINC) src/ara338 -include-runtime -d $(JAR)

test: build
	$(KOTLINC) tests/TestAra338.kt -cp $(JAR) -include-runtime -d $(TEST_JAR)
	$(JAVA) -Dfile.encoding=UTF-8 -cp $(TEST_JAR):$(JAR) ara338.TestAra338Kt

demo: build
	./bin/ara338 demo

version: build
	./bin/ara338 --version

assets: build
	sh tools/gerar_svg.sh
	python3 tools/make_gifs.py

clean:
	rm -rf build

.PHONY: build test demo version assets clean
