# Builds the web app into a Tomcat container for Google Cloud Run.
# Database settings come from environment variables set in Cloud Run:
#   OES_DB_URL, OES_DB_USER, OES_DB_PASSWORD
FROM tomcat:10.1-jdk21-temurin

WORKDIR /usr/local/tomcat
RUN rm -rf webapps/*

# The app is served at the root address (/), not /oes.
COPY WebContent webapps/ROOT
COPY src /tmp/src
RUN mkdir -p webapps/ROOT/WEB-INF/classes \
 && find /tmp/src -name '*.java' > /tmp/sources.txt \
 && javac -encoding UTF-8 --release 17 \
      -cp "lib/servlet-api.jar:webapps/ROOT/WEB-INF/lib/*" \
      -d webapps/ROOT/WEB-INF/classes @/tmp/sources.txt \
 && rm -rf /tmp/src /tmp/sources.txt

# Cloud Run sends traffic to port 8080, Tomcat's default.
EXPOSE 8080
CMD ["catalina.sh", "run"]
