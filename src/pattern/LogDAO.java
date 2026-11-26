package pattern;

import dao.IDao;
import java.util.List;

public class LogDAO<T> implements IDao<T> {

    private IDao<T> dao;

    public LogDAO(IDao<T> dao) {
        this.dao = dao;
    }

    @Override
    public void salvar(T objeto) {
        System.out.println("Salvando registro...");
        dao.salvar(objeto);
    }

    @Override
    public void atualizar(T objeto) {
        System.out.println("Atualizando registro...");
        dao.atualizar(objeto);
    }

    @Override
    public void excluir(Integer id) {
        System.out.println("Excluindo registro...");
        dao.excluir(id);
    }

    @Override
    public T buscarPorId(Integer id) {
        return dao.buscarPorId(id);
    }

    @Override
    public List<T> listarTodos() {
        return dao.listarTodos();
    }
}
