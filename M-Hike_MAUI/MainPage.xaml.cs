using M_Hike;
using System.Collections.ObjectModel;

namespace M_Hike;

public partial class MainPage : ContentPage
{
    DatabaseService _dbService;
    ObservableCollection<Hike> _hikes = new ObservableCollection<Hike>();

    public MainPage(DatabaseService dbService)
    {
        InitializeComponent();
        _dbService = dbService;
        CollHikes.ItemsSource = _hikes;
    }

    protected override async void OnAppearing()
    {
        base.OnAppearing();
        await LoadHikes();
    }

    private async Task LoadHikes()
    {
        var hikeList = await _dbService.GetHikesAsync();
        _hikes.Clear();
        foreach (var hike in hikeList)
        {
            _hikes.Add(hike);
        }
    }

    private async void OnSaveClicked(object sender, EventArgs e)
    {
        if (string.IsNullOrWhiteSpace(EntName.Text))
        {
            await DisplayAlert("Error", "Name is required", "OK");
            return;
        }

        var newHike = new Hike
        {
            Name = EntName.Text,
            Location = EntLocation.Text,
            Date = (DateTime)DpDate.Date,
            Length = double.TryParse(EntLength.Text, out double l) ? l : 0.0,
            Difficulty = PckDifficulty.SelectedItem?.ToString() ?? "Easy",
            Description = EdDescription.Text
        };

        await _dbService.AddHikeAsync(newHike);

        // Reset UI
        EntName.Text = string.Empty;
        EntLocation.Text = string.Empty;
        EntLength.Text = string.Empty;
        EdDescription.Text = string.Empty;

        await LoadHikes();
        await DisplayAlert("Success", "Hike Saved!", "OK");
    }
}