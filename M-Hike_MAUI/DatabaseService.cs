using SQLite;

namespace M_Hike
{
    public class DatabaseService
    {
        SQLiteAsyncConnection _database;

        async Task Init()
        {
            if (_database is not null)
                return;

            // This sets up the database file path automatically
            var dbPath = Path.Combine(FileSystem.AppDataDirectory, "MHikeM.db3");

            _database = new SQLiteAsyncConnection(dbPath);

            // This creates the table if it doesn't exist
            await _database.CreateTableAsync<Hike>();
        }

        // CREATE
        public async Task AddHikeAsync(Hike hike)
        {
            await Init();
            await _database.InsertAsync(hike);
        }

        // READ ALL
        public async Task<List<Hike>> GetHikesAsync()
        {
            await Init();
            return await _database.Table<Hike>().ToListAsync();
        }

        // DELETE (Optional but good to have)
        public async Task DeleteHikeAsync(Hike hike)
        {
            await Init();
            await _database.DeleteAsync(hike);
        }
    }
}