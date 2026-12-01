package com.ifpb.atividade.unit;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Suíte Geral de Testes de Unidade (RF-01 a RF-07)")
@SelectClasses({
        Rf01CadastroTarefaUnitTest.class,
        Rf02PriorizarTarefaUnitTest.class,
        Rf03CancelarTarefaUnitTest.class,
        Rf04FinalizarTarefaUnitTest.class,
        Rf05ListarTarefasUnitTest.class,
        Rf06ListarTarefasFinalizadasUnitTest.class,
        Rf07PesquisarTarefasUnitTest.class
})
public class SuiteTestesUnidade {
}
