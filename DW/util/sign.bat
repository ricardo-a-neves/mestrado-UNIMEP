@echo off
for %%i in (..\deploy\*.jar) do jarsigner -keystore dw.keystore -storepass %1 %%i dw
