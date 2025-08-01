@echo off
for %%i in (..\deploy\jars\*.jar) do (
  mkdir t
  cd t
  jar xf %%~fi
  del META-INF\* /q /f
  jar cf ..\z\%%~ni.jar .
  cd ..
  rd t /s /q
)
