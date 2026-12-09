package projectlabyrinth.model;

import java.util.List;

//ezen az interfészen keresztül menti és kéri le a backend a ranglistát
public interface HighScoreRepository
{
    void save(HighScore score) throws StorageException;
    List<HighScore> findTop(int limit) throws StorageException;
    void deleteAll() throws StorageException;
}