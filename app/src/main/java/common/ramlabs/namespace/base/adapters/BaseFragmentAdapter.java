package common.ramlabs.namespace.base.adapters;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;
import android.view.ViewGroup;

import java.util.HashMap;

public class BaseFragmentAdapter extends FragmentStatePagerAdapter {

    private class GenericFragment
    {
        private String title;
        private Fragment fragment;

        public GenericFragment(String title, Fragment fragment) {
            this.title = title;
            this.fragment = fragment;
        }

        public String getTitle() {
            return title;
        }

        public Fragment getFragment() {
            return fragment;
        }
    }

    private HashMap<Integer, GenericFragment> fragments;

    public BaseFragmentAdapter(FragmentManager fm) {
        super(fm);
        this.fragments = new HashMap<>();
    }

    public int addFragment (String title, Fragment fragment)
    {
        return addFragment (title, fragment, getCount());
    }

    public int addFragment (String title, Fragment fragment, int position)
    {
        fragments.put(position, new GenericFragment(title, fragment));
        return position;
    }

    @Override
    public Fragment getItem(int position) {
        return fragments.get(position).getFragment();
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        Fragment fragment = (Fragment) super.instantiateItem(container, position);
        return fragment;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        super.destroyItem(container, position, object);
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return fragments.get(position).getTitle();
    }

    @Override
    public int getItemPosition(Object object) {
        int position = -1;

        for (GenericFragment fragment: fragments.values()) {
            position ++;

            if (fragment.equals(object))
                return position;
        }

        return -1;
    }

    @Override
    public int getCount() {
        return fragments.size();
    }
}