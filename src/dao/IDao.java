package dao;

import exception.SistemaException;
import java.util.List;

public interface IDao<T> {

    void salvar(T objeto);
    void atualizar(T objeto);
    void excluir(Integer id);
    T buscarPorId(Integer id);
    List<T> listarTodos();

    default T buscarObrigatorio(Integer id, String entidade)
            throws SistemaException {

        T objeto = buscarPorId(id);

        if (objeto == null) {
            throw new SistemaException(
                    entidade + " com ID " + id + " não encontrado!"
            );
        }

        return objeto;
    }
}