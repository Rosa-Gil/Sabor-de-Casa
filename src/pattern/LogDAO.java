package pattern;

import dao.IDao;
import java.util.List;

// PATTERN ESTRUTURAL - DECORATOR: adiciona funcionalidades de log sem modificar o DAO original.
public class LogDAO<T> implements IDao<T> {

    private final IDao<T> dao;

    public LogDAO(IDao<T> dao) {
        if (dao == null) {
            throw new IllegalArgumentException("DAO não pode ser nulo.");
        }

        this.dao = dao;
    }

    @Override
    public void salvar(T objeto) {
        System.out.println("[LOG] Salvando registro...");
        dao.salvar(objeto);
        System.out.println("[LOG] Registro salvo!");
    }

    @Override
    public void atualizar(T objeto) {
        System.out.println("[LOG] Atualizando registro...");
        dao.atualizar(objeto);
        System.out.println("[LOG] Registro atualizado!");
    }

    @Override
    public void excluir(Integer id) {
        System.out.println("[LOG] Excluindo registro...");
        dao.excluir(id);
        System.out.println("[LOG] Registro excluído!");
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
