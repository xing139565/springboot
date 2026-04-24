package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 为什么这个文件是整个 Spring Boot 项目的入口文件？
 * 
 * 主要有两个原因（你可以把它对标为前端 Vue/React 项目中的 main.js / index.js）：
 * 
 * 1. Java 语言的特性 - main() 方法：
 *    在 Java 中，任何包含 `public static void main(String[] args)` 方法的类，都可以作为程序运行的起点。
 *    当项目启动时，Java 虚拟机 (JVM) 就是从这个方法开始执行的。
 * 
 * 2. Spring Boot 的核心魔法 - @SpringBootApplication 注解：
 *    这个注解相当于告诉 Spring Boot：“这是一个主程序，请从这里开始接管一切！”
 *    它在底层做了几件重要的事情（其中最重要的一件叫“组件扫描”）：
 *    它会自动以当前文件所在的包（com.example.demo）为根目录，去扫描它下面所有子文件夹。
 *    把你写的带有 @RestController (接待员)、@Service (主厨)、@Repository (仓管员) 等标签的类都收集起来，放进前面提到的全局容器里。
 */
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		// 这一行代码是真正的“启动开关”。
		// 它会启动内置的 Web 服务器（比如 Tomcat），并开始加载所有的组件和配置，把你的后端服务真正跑起来。
		SpringApplication.run(DemoApplication.class, args);
	}

}
 