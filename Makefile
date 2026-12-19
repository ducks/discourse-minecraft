.PHONY: build test live setup run lint install-hooks release
PAPER := paper-1.21.11-133.jar
SHA := 2b1e11c038d4ea44d7932c3bbd00c41b120f7e5b7824dd008fdc4dd18e5e8db1
FORUM ?= http://127.0.0.1:3063

build:
	mvn -B -ntp package

test:
	mvn -B -ntp test

live:
	FORUM=$(FORUM) mvn -B -ntp package

server/$(PAPER):
	mkdir -p server
	curl -fLS --retry 2 -A 'discourse-noticeboard/20261219 (https://github.com/ducks)' https://fill-data.papermc.io/v1/objects/$(SHA)/$(PAPER) -o $@.part
	echo "$(SHA)  $@.part" | sha256sum -c -
	mv $@.part $@

setup: build server/$(PAPER)
	mkdir -p server/plugins
	cp target/discourse-minecraft-20261219.jar server/plugins/DiscourseBoard.jar
	test -e server/server.properties || printf 'server-ip=127.0.0.1\nonline-mode=true\n' >server/server.properties

run: setup
	cd server && java -Xmx2G -jar $(PAPER) --nogui

lint:
	mvn -B -ntp test-compile

install-hooks:
	git config core.hooksPath .githooks

release: build
	jar tf target/discourse-minecraft-20261219.jar | grep -x plugin.yml
