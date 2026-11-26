package dao;

import model.Entidade;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class AbstractDAO<T extends Entidade> implements IDao<T> {

    protected List<T> listaMemoria = new ArrayList<>();
    private int proximoId = 1;

    @Override
    public void salvar(T objeto) {
        objeto.setId(proximoId++);
        listaMemoria.add(objeto);
    }

    @Override
    public void atualizar(T objeto) {
        for (int i = 0; i < listaMemoria.size(); i++) {
            if (Objects.equals(listaMemoria.get(i).getId(), objeto.getId())) {
                listaMemoria.set(i, objeto);
                return;
            }
        }
    }

    @Override
    public void excluir(Integer id) {
        listaMemoria.removeIf(o -> Objects.equals(o.getId(), id));
    }

    @Override
    public T buscarPorId(Integer id) {
        return listaMemoria.stream()
                .filter(o -> Objects.equals(o.getId(), id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(listaMemoria);
    }
}
