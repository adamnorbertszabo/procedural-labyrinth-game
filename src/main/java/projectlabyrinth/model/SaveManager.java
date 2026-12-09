package projectlabyrinth.model;

import java.util.List;

public class SaveManager
{
    private final SaveRepository repository;

    public SaveManager(SaveRepository repository)
    {
        this.repository = repository;
    }

    public void save(SavedGame game) throws StorageException
    {
        if (game.saveName() == null || game.saveName().trim().isEmpty())
        {
            throw new IllegalArgumentException("A mentés neve nem lehet üres!");
        }
        repository.save(game);
    }

    public SavedGame load(String saveName) throws StorageException
    {
        return repository.load(saveName);
    }

    public List<String> listSaveNames() throws StorageException
    {
        return repository.listSaveNames();
    }

    public void delete(String saveName) throws StorageException
    {
        repository.delete(saveName);
    }
}