package projectlabyrinth.model;

import java.util.List;

public interface SaveRepository
{
    void save(SavedGame game) throws StorageException;
    SavedGame load(String saveName) throws StorageException;
    List<String> listSaveNames() throws StorageException;
    void delete(String saveName) throws StorageException;
}