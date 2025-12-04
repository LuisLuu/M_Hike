using SQLite;

namespace M_Hike
{
    public class Hike
    {
        [PrimaryKey, AutoIncrement]
        public int Id { get; set; }

        public string Name { get; set; }
        public string Location { get; set; }
        public DateTime Date { get; set; }
        public double Length { get; set; } // Storing as double like Android
        public string Difficulty { get; set; }
        public string Description { get; set; }
    }
}