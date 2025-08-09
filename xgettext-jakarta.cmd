set PROJECT_ROOT=%~dp0

call %PROJECT_ROOT%configuration.cmd  

echo %PROJECT_ROOT%

java -jar %PROJECT_ROOT%target\xgettext-jakarta-0.1.0-SNAPSHOT.jar  %*

