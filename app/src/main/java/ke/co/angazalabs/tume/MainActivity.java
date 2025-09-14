package ke.co.angazalabs.tume;

import static androidx.navigation.ui.NavigationUI.setupActionBarWithNavController;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import ke.co.angazalabs.tume.db.DatabaseHelper;
import ke.co.angazalabs.tume.entity.Setting;
import ke.co.angazalabs.tume.util.MyApplication;
import ke.co.angazalabs.tume.util.NetworkStateChecker;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener, DrawerLocker {
    public static final String EXTRA_MESSAGE = "ke.co.angazalabs.tume.MESSAGE";
    public DrawerLayout drawerLayout;
    public Toolbar toolbar;
    public ActionBarDrawerToggle actionBarDrawerToggle;
    private NavController navController;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        //hide action bar
        if(getSupportActionBar() != null)
            getSupportActionBar().hide();

        db = new DatabaseHelper(this);

        Setting setting = db.getSetting("device");

        if(setting != null){
            ((MyApplication) this.getApplication()).setDeviceid(setting.getValue());
        }

        registerReceiver(new NetworkStateChecker(), new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        // drawer layout instance to toggle the menu icon to open
        // drawer and back button to close drawer
        drawerLayout = findViewById(R.id.my_drawer_layout);

        actionBarDrawerToggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.nav_open, R.string.nav_close);
        // pass the Open and Close toggle for the drawer layout listener
        // to toggle the button
        drawerLayout.addDrawerListener(actionBarDrawerToggle);

        actionBarDrawerToggle.syncState();

        // to make the Navigation drawer icon always appear on the action bar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.home_dest);



        NavHostFragment hostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        navController = hostFragment.getNavController();

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph())
                .setDrawerLayout(drawerLayout)
                .build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);


        //setDrawer_Locked();
        //setupActionBarWithNavController(this, navController);


       //navController.navigate(R.id.home_destination);

        //FragmentManager fragmentManager = getSupportFragmentManager();
        //HomeFragment fragment = new HomeFragment();
        //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
        //Intent serviceIntent = new Intent(this, DataSync.class);
        //startService(serviceIntent);
    }










    // override the onOptionsItemSelected()
    // function to implement
    // the item click listener callback
    // to open and close the navigation
    // drawer when the icon is clicked
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        if (actionBarDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            //return true;
            Intent intent = new Intent(this,PinActivity.class);
            Setting setting = db.getSetting("pin");
            String pin = "";
            if (setting != null)
                pin = setting.getValue();
            intent.putExtra("pin", pin);
            intent.putExtra("fragment", 0);
            requestPinLauncher.launch(intent);

        }else if(id == R.id.action_device) {
            navController.navigate(R.id.login_destination);
        }else if(id == R.id.action_users){
            navController.navigate(R.id.user_destination);
        }

        return super.onOptionsItemSelected(item);
    }

    private ActivityResultLauncher<Intent> requestPinLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    new ActivityResultCallback<ActivityResult>() {
                        @Override
                        public void onActivityResult(ActivityResult result) {
                            if(result.getResultCode() == 100){
                                int fragment = result.getData().getIntExtra("fragment",0);
                                switch(fragment) {
                                    case 0:
                                        navController.navigate(R.id.settings_destination);
                                        break;
                                    case 1:
                                        navController.navigate(R.id.account_destination);
                                        break;
                                    case 2:
                                        navController.navigate(R.id.service_destination);
                                        break;
                                    case 3:
                                        navController.navigate(R.id.job_destination);
                                        break;
                                    case 4:
                                        navController.navigate(R.id.employee_destination);
                                        break;
                                    case 5:
                                        navController.navigate(R.id.home_destination);
                                        break;
                                    case 6:
                                        navController.navigate(R.id.report_destination);
                                        break;


                                }
                            }
                            if(result.getResultCode() == 200){
                                Toast.makeText(getParent(), "Cancelled", Toast.LENGTH_SHORT).show();
                            }
                            if(result.getResultCode() == 300){
                                Toast.makeText(getParent(), "Wrong PIN", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });



    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        //Fragment fragment = null;
        //FragmentManager fragmentManager = getSupportFragmentManager();
        int fragment = 0;
        if (id == R.id.account_dest) {
            //fragment = new AccountFragment();
            fragment = 1;
            navController.navigate(R.id.account_destination);
        } else if (id == R.id.service_dest) {
            //fragment = new ServiceFragment();
            fragment = 2;
            //navController.navigate(R.id.service_destination);
        } else if (id == R.id.jobs_dest){
            //fragment = new JobFragment();
            fragment = 3;
            //navController.navigate(R.id.job_destination);
        } else if (id == R.id.employees_dest){
            //fragment = new EmployeeFragment();
            fragment = 4;
            //navController.navigate(R.id.employee_destination);
        }else if (id == R.id.home_dest){
            //fragment = new HomeFragment();
            fragment = 5;
            navController.navigate(R.id.home_destination);
        }else if (id == R.id.reports_dest){
            fragment = 6;
            //navController.navigate(R.id.report_destination);
        }

        if(fragment != 1 && fragment != 5) {
            Intent intent = new Intent(this, PinActivity.class);
            intent.putExtra("fragment", fragment);
            requestPinLauncher.launch(intent);
        }



        item.setChecked(true);
        setTitle(item.getTitle());
        //fragmentManager.beginTransaction().replace(R.id.frameLayout, fragment).commit();
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.my_drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.my_drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return navController.navigateUp();
    }

    @Override
    public void setDrawer_Locked(){
        if(drawerLayout != null) {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            //toolbar.setNavigationIcon(null);
            getSupportActionBar().hide();
        }
    }

    @Override
    public void setDrawer_Unlocked() {
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);

        if(getSupportActionBar() != null)
            getSupportActionBar().show();

    }
}