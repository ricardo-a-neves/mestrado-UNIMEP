@echo off

set FIREBIRD=../firebird
set PATH=../firebird;%PATH%

set CP=
set CP=%CP%;../lib/dw.jar
set CP=%CP%;../lib/ant-antlr-1.6.5.jar
set CP=%CP%;../lib/antlr-2.7.6.jar
set CP=%CP%;../lib/asm-attrs.jar
set CP=%CP%;../lib/asm.jar
set CP=%CP%;../lib/c3p0-0.9.1.jar
set CP=%CP%;../lib/cglib-2.1.3.jar
set CP=%CP%;../lib/commons-collections-2.1.1.jar
set CP=%CP%;../lib/commons-logging-1.0.4.jar
set CP=%CP%;../lib/concurrent-1.3.2.jar
set CP=%CP%;../lib/dom4j-1.6.1.jar
set CP=%CP%;../lib/ehcache-1.2.3.jar
set CP=%CP%;../lib/ejb3-persistence.jar
set CP=%CP%;../lib/hibernate-annotations.jar
set CP=%CP%;../lib/hibernate-commons-annotations.jar
set CP=%CP%;../lib/hibernate-entitymanager.jar
set CP=%CP%;../lib/hibernate-validator.jar
set CP=%CP%;../lib/hibernate3.jar
set CP=%CP%;../lib/itext-1.3.1.jar
set CP=%CP%;../lib/jasperreports-2.0.0.jar
set CP=%CP%;../lib/javassist.jar
set CP=%CP%;../lib/jaybird-full-2.1.2.jar
set CP=%CP%;../lib/jboss-archive-browsing.jar
set CP=%CP%;../lib/jta.jar
set CP=%CP%;../lib/log4j-1.2.11.jar
set CP=%CP%;../lib/log4j-1.2.14.jar
set CP=%CP%;../lib/mysql-connector-java-5.0.8-bin.jar
set CP=%CP%;../lib/ojdbc14.jar
set CP=%CP%;../lib/orai18n.jar

set APPDATA=..

start javaw -Djava.library.path=../firebird -classpath "%CP%" dw.ui.Application

cls
