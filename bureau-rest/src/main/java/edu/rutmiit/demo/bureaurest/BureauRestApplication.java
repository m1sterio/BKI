package edu.rutmiit.demo.bureaurest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.hateoas.config.EnableHypermediaSupport;

@SpringBootApplication(
        scanBasePackages = {"edu.rutmiit.demo.bureaurest", "edu.rutmiit.demo.creditapicontract", "edu.rutmiit.demo.events"},
        exclude = {DataSourceAutoConfiguration.class}
)
@EnableHypermediaSupport(type = EnableHypermediaSupport.HypermediaType.HAL)
public class BureauRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(BureauRestApplication.class, args);
    }

}
