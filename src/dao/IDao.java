package dao;

import java.util.List;

public interface IDao<T> {

    void salvar(T objeto);
    void atualizar(T objeto);
    void excluir(Integer id);
    T buscarPorId(Integer id);
    List<T> listarTodos();
}
