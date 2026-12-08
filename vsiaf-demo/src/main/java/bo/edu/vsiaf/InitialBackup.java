package bo.edu.vsiaf;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
class InitialBackup {
 @Bean ApplicationRunner respaldoInicial(RespaldoController controller){return args->{if(controller.listar().isEmpty())controller.respaldar(new RespaldoController.Nombre("Copia inicial de datos de demostración","SISTEMA"));};}
}
