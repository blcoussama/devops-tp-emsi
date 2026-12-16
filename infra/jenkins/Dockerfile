FROM jenkins/jenkins:lts-jdk21
USER root
# Maven repris de l'image officielle (pas de téléchargement dans le pipeline)
COPY --from=maven:3.9-eclipse-temurin-17 /usr/share/maven /opt/maven
RUN ln -s /opt/maven/bin/mvn /usr/local/bin/mvn
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
# plugins Jenkins, avec nouvelles tentatives et cache conservé entre deux constructions
RUN --mount=type=cache,target=/plugin-cache \
    for i in 1 2 3 4 5 6; do CACHE_DIR=/plugin-cache jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt && exit 0; sleep 10; done; exit 1
# autorise Git à lire la copie locale du dépôt (montée en lecture seule, autre propriétaire)
RUN git config --system --add safe.directory /repo && git config --system --add safe.directory /repo/.git
COPY casc.yaml /usr/share/jenkins/casc.yaml
USER jenkins
